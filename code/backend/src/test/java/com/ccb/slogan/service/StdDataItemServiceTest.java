package com.ccb.slogan.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.mapper.StdDataItemMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StdDataItemServiceTest {

    @Autowired
    private StdDataItemService stdDataItemService;

    @Autowired
    private StdDataItemMapper stdDataItemMapper;

    private StdDataItem createItem(String code, String cnName, String major, String minor) {
        StdDataItem item = new StdDataItem();
        item.setItemCode(code);
        item.setCnName(cnName);
        item.setEnShortName("test_en_" + code);
        item.setMajorClass(major);
        item.setMinorClass(minor);
        item.setStatus("Y");
        item.setOracleFormat("VARCHAR2(100)");
        item.setMysqlFormat("VARCHAR(100)");
        item.setCreatedTime(LocalDateTime.now());
        item.setUpdatedTime(LocalDateTime.now());
        stdDataItemMapper.insert(item);
        return item;
    }

    // ============================================================
    // Seam 1: getCategoryTree()
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("getCategoryTree: build category tree with major-minor classes")
    void shouldBuildCategoryTree() {
        createItem("CAT001", "customer id", "Customer", "Basic");
        createItem("CAT002", "customer name", "Customer", "Basic");
        createItem("CAT003", "account id", "Account", "Detail");
        createItem("CAT004", "txn amount", "Transaction", "Flow");

        List<Map<String, Object>> tree = stdDataItemService.getCategoryTree();

        assertThat(tree).isNotEmpty();
        Map<String, Object> firstMajor = tree.get(0);
        assertThat(firstMajor).containsKeys("label", "type", "children");
        assertThat(firstMajor.get("type")).isEqualTo("major");

        for (Map<String, Object> majorNode : tree) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> children = (List<Map<String, Object>>) majorNode.get("children");
            assertThat(children).isNotEmpty();
            for (Map<String, Object> minorNode : children) {
                assertThat(minorNode).containsKeys("label", "type", "majorClass", "minorClass");
                assertThat(minorNode.get("type")).isEqualTo("minor");
            }
        }
    }

    @Test
    @Order(2)
    @DisplayName("getCategoryTree: deactivated items excluded from tree")
    void shouldExcludeDeactivatedItemsFromTree() {
        createItem("CAT010", "active item", "Customer", "Basic");
        StdDataItem deactivated = createItem("CAT011", "deactivated item", "Customer", "Deprecated");
        deactivated.setStatus("N");
        stdDataItemMapper.updateById(deactivated);

        List<Map<String, Object>> tree = stdDataItemService.getCategoryTree();
        assertThat(tree).isNotEmpty();

        for (Map<String, Object> majorNode : tree) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> children = (List<Map<String, Object>>) majorNode.get("children");
            for (Map<String, Object> minorNode : children) {
                assertThat(minorNode.get("minorClass")).isNotEqualTo("Deprecated");
            }
        }
    }

    // ============================================================
    // Seam 2: search(keyword, itemCode, majorClass, minorClass)
    // ============================================================

    @Test
    @Order(3)
    @DisplayName("search: fuzzy match by cnName")
    void shouldSearchByCnNameKeyword() {
        createItem("S001", "customer id", "Customer", "Basic");
        createItem("S002", "account id", "Account", "Detail");
        createItem("S003", "customer name", "Customer", "Basic");

        List<StdDataItem> results = stdDataItemService.search("customer", null, null, null);

        assertThat(results).hasSize(2);
        assertThat(results).extracting(StdDataItem::getCnName)
                .allMatch(name -> name.contains("customer"));
    }

    @Test
    @Order(4)
    @DisplayName("search: exact match by itemCode")
    void shouldSearchByItemCode() {
        createItem("S010", "exact code item", "Test", "Test");

        List<StdDataItem> results = stdDataItemService.search(null, "S010", null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getItemCode()).isEqualTo("S010");
    }

    @Test
    @Order(5)
    @DisplayName("search: filter by majorClass and minorClass")
    void shouldSearchByCategory() {
        createItem("S020", "matched item", "Transaction", "Flow");
        createItem("S021", "unmatched item", "Customer", "Basic");

        List<StdDataItem> results = stdDataItemService.search(null, null, "Transaction", "Flow");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getItemCode()).isEqualTo("S020");
    }

    @Test
    @Order(6)
    @DisplayName("search: combined conditions")
    void shouldSearchWithCombinedConditions() {
        createItem("S030", "combined keyword test", "Transaction", "Flow");
        createItem("S031", "other item", "Transaction", "Flow");

        List<StdDataItem> results = stdDataItemService.search("combined", null, "Transaction", "Flow");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getItemCode()).isEqualTo("S030");
    }

    @Test
    @Order(7)
    @DisplayName("search: empty list when no match")
    void shouldReturnEmptyWhenNoMatch() {
        List<StdDataItem> results = stdDataItemService.search("nonexistent", null, null, null);
        assertThat(results).isEmpty();
    }

    // ============================================================
    // Seam 3: getByCategory(majorClass, minorClass)
    // ============================================================

    @Test
    @Order(8)
    @DisplayName("getByCategory: get items by major and minor class")
    void shouldGetByCategory() {
        createItem("GC001", "Item A", "Transaction", "Flow");
        createItem("GC002", "Item B", "Transaction", "Flow");
        createItem("GC003", "Item C", "Customer", "Basic");

        List<StdDataItem> results = stdDataItemService.getByCategory("Transaction", "Flow");

        assertThat(results).hasSize(2);
        assertThat(results).extracting(StdDataItem::getItemCode)
                .containsExactlyInAnyOrder("GC001", "GC002");
    }

    @Test
    @Order(9)
    @DisplayName("getByCategory: get by major class only")
    void shouldGetByMajorClassOnly() {
        createItem("GC010", "Item A", "Transaction", "Flow");
        createItem("GC011", "Item B", "Transaction", "Summary");

        List<StdDataItem> results = stdDataItemService.getByCategory("Transaction", null);

        assertThat(results).hasSize(2);
    }

    @Test
    @Order(10)
    @DisplayName("getByCategory: empty list for unknown category")
    void shouldReturnEmptyForUnknownCategory() {
        List<StdDataItem> results = stdDataItemService.getByCategory("UnknownMajor", "UnknownMinor");
        assertThat(results).isEmpty();
    }

    // ============================================================
    // Seam 4: importFromExcel(inputStream)
    // ============================================================

    /**
     * Build a minimal .xlsx file with the given row data for the data item import template.
     * Row data maps column index (0-based) -> cell value.
     */
    private InputStream buildImportExcel(List<String[]> rowDataList) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        // Write header row (row 0) — just placeholders, EasyExcel uses headRowNumber=1
        Row header = sheet.createRow(0);
        for (int i = 0; i < 44; i++) {
            header.createCell(i).setCellValue("Col" + i);
        }

        // Write data rows starting from row 1
        for (int r = 0; r < rowDataList.size(); r++) {
            Row row = sheet.createRow(r + 1);
            String[] values = rowDataList.get(r);
            for (int c = 0; c < values.length && c < 44; c++) {
                if (values[c] != null) {
                    row.createCell(c).setCellValue(values[c]);
                }
            }
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        workbook.write(bos);
        workbook.close();
        return new ByteArrayInputStream(bos.toByteArray());
    }

    /**
     * Build row data with required fields set, others null.
     * Column indices: 0=itemCode, 1=category, 2=majorClass, 3=minorClass,
     * 4=enShortName, 5=cnName, 15=dataCategory, 27=oracleFormat, 32=mysqlFormat,
     * 34=xmlDataType, 35=xmlDataLength(integer string), 41=status
     */
    private String[] buildRow(String itemCode, String cnName, String major, String minor,
                               String dataCategory, String oracleFormat, String mysqlFormat,
                               String xmlDataType, String xmlDataLength, String status) {
        String[] row = new String[44];
        row[0] = itemCode;
        row[1] = "BizData";
        row[2] = major;
        row[3] = minor;
        row[4] = "en_" + (itemCode != null ? itemCode : "x");
        row[5] = cnName;
        row[15] = dataCategory;
        row[27] = oracleFormat;
        row[32] = mysqlFormat;
        row[34] = xmlDataType;
        row[35] = xmlDataLength;
        row[41] = status;
        return row;
    }

    @Test
    @Order(11)
    @DisplayName("importFromExcel: add new items")
    void shouldImportNewItems() throws Exception {
        List<String[]> rows = new java.util.ArrayList<>();
        rows.add(buildRow("IMP001", "Imported Item 1", "Customer", "Basic",
                "编码类", "VARCHAR2(100)", "VARCHAR(100)", "C", "18", "Y"));
        InputStream is = buildImportExcel(rows);

        Map<String, Object> result = stdDataItemService.importFromExcel(is);

        assertThat(result.get("added")).isEqualTo(1);
        assertThat(result.get("updated")).isEqualTo(0);

        StdDataItem saved = stdDataItemMapper.selectOne(
                new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, "IMP001"));
        assertThat(saved).isNotNull();
        assertThat(saved.getCnName()).isEqualTo("Imported Item 1");
    }

    @Test
    @Order(12)
    @DisplayName("importFromExcel: update existing items")
    void shouldUpdateExistingItems() throws Exception {
        createItem("IMP010", "Old Name", "Customer", "Basic");

        List<String[]> rows = new java.util.ArrayList<>();
        rows.add(buildRow("IMP010", "New Name", "Customer", "Basic",
                "编码类", "VARCHAR2(100)", "VARCHAR(100)", "C", "18", "Y"));
        InputStream is = buildImportExcel(rows);

        Map<String, Object> result = stdDataItemService.importFromExcel(is);

        assertThat(result.get("added")).isEqualTo(0);
        assertThat(result.get("updated")).isEqualTo(1);

        StdDataItem updated = stdDataItemMapper.selectOne(
                new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, "IMP010"));
        assertThat(updated.getCnName()).isEqualTo("New Name");
    }

    @Test
    @Order(13)
    @DisplayName("importFromExcel: deactivate items not in import file")
    void shouldDeactivateMissingItems() throws Exception {
        createItem("IMP020", "Will Be Deactivated", "Customer", "Basic");
        assertThat(getStatusByCode("IMP020")).isEqualTo("Y");

        List<String[]> rows = new java.util.ArrayList<>();
        rows.add(buildRow("IMP021", "Other Item", "Customer", "Basic",
                "编码类", "VARCHAR2(100)", "VARCHAR(100)", "C", "18", "Y"));
        InputStream is = buildImportExcel(rows);

        Map<String, Object> result = stdDataItemService.importFromExcel(is);

        // IMP020 not in import file => should be deactivated
        assertThat(result.get("deactivated")).isNotNull();
        assertThat((Integer) result.get("deactivated")).isGreaterThanOrEqualTo(1);
        assertThat(getStatusByCode("IMP020")).isEqualTo("N");
    }

    @Test
    @Order(14)
    @DisplayName("importFromExcel: report error for empty item code")
    void shouldReportErrorForEmptyCode() throws Exception {
        List<String[]> rows = new java.util.ArrayList<>();
        rows.add(buildRow("", "Empty Code", "Customer", "Basic",
                "编码类", "VARCHAR2(100)", "VARCHAR(100)", "C", "18", "Y"));
        InputStream is = buildImportExcel(rows);

        Map<String, Object> result = stdDataItemService.importFromExcel(is);

        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) result.get("errors");
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0)).contains("数据项编号不能为空");
    }

    @Test
    @Order(15)
    @DisplayName("importFromExcel: report error for invalid data category")
    void shouldReportErrorForInvalidDataCategory() throws Exception {
        List<String[]> rows = new java.util.ArrayList<>();
        String[] row = buildRow("IMP030", "Valid Name", "Customer", "Basic",
                "InvalidCategory", "VARCHAR2(100)", "VARCHAR(100)", "C", "18", "Y");
        rows.add(row);
        InputStream is = buildImportExcel(rows);

        Map<String, Object> result = stdDataItemService.importFromExcel(is);

        @SuppressWarnings("unchecked")
        List<String> errors = (List<String>) result.get("errors");
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0)).contains("数据类别");
    }

    private String getStatusByCode(String itemCode) {
        StdDataItem item = stdDataItemMapper.selectOne(
                new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, itemCode));
        return item != null ? item.getStatus() : null;
    }
}
