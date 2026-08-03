package com.ccb.slogan.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.entity.StdCodeValue;
import com.ccb.slogan.mapper.StdCodeValueMapper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StdCodeValueServiceTest {

    @Autowired
    private StdCodeValueService stdCodeValueService;

    @Autowired
    private StdCodeValueMapper stdCodeValueMapper;

    private StdCodeValue createValue(String domainCode, String domainCnName,
                                      String codeValue, String codeCnName) {
        StdCodeValue v = new StdCodeValue();
        v.setDomainCode(domainCode);
        v.setDomainCnName(domainCnName);
        v.setCodeValue(codeValue);
        v.setCodeCnName(codeCnName);
        stdCodeValueMapper.insert(v);
        return v;
    }

    // ============================================================
    // Seam 5: search(domainName, codeValue, codeName)
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("search: fuzzy match by domain name")
    void shouldSearchByDomainName() {
        createValue("D001", "Gender", "1", "Male");
        createValue("D001", "Gender", "2", "Female");
        createValue("D002", "Status", "A", "Active");

        List<StdCodeValue> results = stdCodeValueService.search("Gender", null, null);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(StdCodeValue::getDomainCnName)
                .allMatch(n -> n.contains("Gender"));
    }

    @Test
    @Order(2)
    @DisplayName("search: fuzzy match by code value")
    void shouldSearchByCodeValue() {
        createValue("D010", "Test", "ABC123", "Alpha");
        createValue("D010", "Test", "XYZ789", "Beta");

        List<StdCodeValue> results = stdCodeValueService.search(null, "ABC", null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCodeValue()).isEqualTo("ABC123");
    }

    @Test
    @Order(3)
    @DisplayName("search: fuzzy match by code cn name")
    void shouldSearchByCodeCnName() {
        createValue("D020", "Test", "001", "Approved");
        createValue("D020", "Test", "002", "Rejected");

        List<StdCodeValue> results = stdCodeValueService.search(null, null, "Approved");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCodeCnName()).isEqualTo("Approved");
    }

    @Test
    @Order(4)
    @DisplayName("search: combined conditions")
    void shouldSearchWithCombinedConditions() {
        createValue("D030", "PaymentType", "PT01", "Credit Card");
        createValue("D030", "PaymentType", "PT02", "Debit Card");
        createValue("D031", "Currency", "CNY", "Yuan");

        List<StdCodeValue> results = stdCodeValueService.search("Payment", "PT", null);

        assertThat(results).hasSize(2);
    }

    // ============================================================
    // Seam 6: getByDomainCode(domainCode)
    // ============================================================

    @Test
    @Order(5)
    @DisplayName("getByDomainCode: get all code values for a domain")
    void shouldGetByDomainCode() {
        createValue("D100", "Color", "R", "Red");
        createValue("D100", "Color", "G", "Green");
        createValue("D100", "Color", "B", "Blue");
        createValue("D101", "Size", "S", "Small");

        List<StdCodeValue> results = stdCodeValueService.getByDomainCode("D100");

        assertThat(results).hasSize(3);
        assertThat(results).extracting(StdCodeValue::getCodeValue)
                .containsExactly("B", "G", "R"); // sorted by codeValue ASC
    }

    @Test
    @Order(6)
    @DisplayName("getByDomainCode: empty list for unknown domain")
    void shouldReturnEmptyForUnknownDomain() {
        List<StdCodeValue> results = stdCodeValueService.getByDomainCode("UNKNOWN");
        assertThat(results).isEmpty();
    }

    // ============================================================
    // Seam 7: importFromExcel(inputStream)
    // ============================================================

    @Test
    @Order(7)
    @DisplayName("importFromExcel: add new code values")
    void shouldImportNewCodeValues() throws Exception {
        InputStream is = buildImportExcel(new String[][]{
                {"CV001", "Gender", "1", "Male"},
                {"CV001", "Gender", "2", "Female"},
        });

        Map<String, Object> result = stdCodeValueService.importFromExcel(is);

        assertThat(result.get("added")).isEqualTo(2);
        assertThat(result.get("updated")).isEqualTo(0);

        List<StdCodeValue> saved = stdCodeValueMapper.selectList(
                new LambdaQueryWrapper<StdCodeValue>().eq(StdCodeValue::getDomainCode, "CV001"));
        assertThat(saved).hasSize(2);
    }

    @Test
    @Order(8)
    @DisplayName("importFromExcel: update existing code values")
    void shouldUpdateExistingCodeValues() throws Exception {
        createValue("CV010", "OldDomain", "1", "OldName");

        InputStream is = buildImportExcel(new String[][]{
                {"CV010", "NewDomain", "1", "NewName"},
        });

        Map<String, Object> result = stdCodeValueService.importFromExcel(is);

        assertThat(result.get("added")).isEqualTo(0);
        assertThat(result.get("updated")).isEqualTo(1);

        StdCodeValue updated = stdCodeValueMapper.selectOne(
                new LambdaQueryWrapper<StdCodeValue>()
                        .eq(StdCodeValue::getDomainCode, "CV010")
                        .eq(StdCodeValue::getCodeValue, "1"));
        assertThat(updated.getCodeCnName()).isEqualTo("NewName");
    }

    @Test
    @Order(9)
    @DisplayName("importFromExcel: report error for empty domain code")
    void shouldReportErrorForEmptyDomainCode() throws Exception {
        InputStream is = buildImportExcel(new String[][]{
                {"", "Name", "1", "Value"},
        });

        Map<String, Object> result = stdCodeValueService.importFromExcel(is);

        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) result.get("errors");
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0)).contains("域编号不能为空");
    }

    @Test
    @Order(10)
    @DisplayName("importFromExcel: report error for empty code value")
    void shouldReportErrorForEmptyCodeValue() throws Exception {
        InputStream is = buildImportExcel(new String[][]{
                {"CV020", "Name", "", "Value"},
        });

        Map<String, Object> result = stdCodeValueService.importFromExcel(is);

        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) result.get("errors");
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0)).contains("代码取值不能为空");
    }

    // ============================================================
    // helpers
    // ============================================================

    private InputStream buildImportExcel(String[][] rows) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        Row header = sheet.createRow(0);
        for (int i = 0; i < 12; i++) {
            header.createCell(i).setCellValue("Col" + i);
        }

        for (int r = 0; r < rows.length; r++) {
            Row row = sheet.createRow(r + 1);
            for (int c = 0; c < rows[r].length; c++) {
                if (rows[r][c] != null) {
                    row.createCell(c).setCellValue(rows[r][c]);
                }
            }
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();
        return new ByteArrayInputStream(bos.toByteArray());
    }
}
