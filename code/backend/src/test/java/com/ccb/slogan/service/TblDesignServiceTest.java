package com.ccb.slogan.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.FieldRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.dto.TableDesignUpdateRequest;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblFieldMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TblDesignServiceTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private TblDesignMapper tblDesignMapper;

    @Autowired
    private TblFieldMapper tblFieldMapper;

    @Autowired
    private StdDataItemMapper stdDataItemMapper;

    @BeforeEach
    void setUp() {
        UserContextHolder.setUserId(1L);
        UserContextHolder.setUsername("test");
        UserContextHolder.setSystemId("TEST_SYS");
    }

    @AfterEach
    void tearDown() {
        UserContextHolder.clear();
    }

    private StdDataItem createDataItem(String code, String cnName, String oracleFmt, String mysqlFmt) {
        StdDataItem item = new StdDataItem();
        item.setItemCode(code);
        item.setCnName(cnName);
        item.setEnShortName("en_" + code);
        item.setMajorClass("Test");
        item.setMinorClass("Test");
        item.setStatus("Y");
        item.setOracleFormat(oracleFmt);
        item.setMysqlFormat(mysqlFmt);
        item.setCreatedTime(LocalDateTime.now());
        item.setUpdatedTime(LocalDateTime.now());
        stdDataItemMapper.insert(item);
        return item;
    }

    private TableDesignRequest buildCreateRequest(String tableCode) {
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode(tableCode);
        req.setSchemaName("TEST_SCHEMA");
        req.setTableEnName("tb_test");
        req.setTableCnName("Test Table");
        req.setDbType("MYSQL");
        req.setTableComment("A test table");
        return req;
    }

    private FieldRequest buildFieldRequest(String itemCode, String fieldEn, String fieldCn, String format) {
        FieldRequest req = new FieldRequest();
        req.setItemCode(itemCode);
        req.setFieldEnName(fieldEn);
        req.setFieldCnName(fieldCn);
        req.setDataFormat(format);
        req.setIsPrimaryKey("N");
        req.setIsNullable("Y");
        return req;
    }

    // ============================================================
    // Seam 8: createDesign(request)
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("createDesign: create table with fields")
    void shouldCreateDesignWithFields() {
        createDataItem("DI001", "customer_id", "CHAR(18)", "CHAR(18)");

        TableDesignRequest req = buildCreateRequest("TBL001");
        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI001", "cst_id", "customer id", "CHAR(18)"));
        req.setFields(fields);

        TblDesign design = tblDesignService.createDesign(req);

        assertThat(design.getId()).isNotNull();
        assertThat(design.getTableCode()).isEqualTo("TBL001");
        assertThat(design.getStatus()).isEqualTo("DRAFT");

        List<TblField> savedFields = tblDesignService.getFields(design.getId());
        assertThat(savedFields).hasSize(1);
        assertThat(savedFields.get(0).getFieldEnName()).isEqualTo("cst_id");
    }

    @Test
    @Order(2)
    @DisplayName("createDesign: reject duplicate table code")
    void shouldRejectDuplicateTableCode() {
        TableDesignRequest req = buildCreateRequest("TBL010");
        tblDesignService.createDesign(req);

        assertThatThrownBy(() -> tblDesignService.createDesign(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库表编号已存在");
    }

    // ============================================================
    // Seam 9: updateDesign(id, request)
    // ============================================================

    @Test
    @Order(3)
    @DisplayName("updateDesign: update draft table basic info")
    void shouldUpdateDraftDesign() {
        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL020"));

        TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
        updateReq.setTableCnName("Updated Name");
        updateReq.setTableComment("Updated comment");

        TblDesign updated = tblDesignService.updateDesign(design.getId(), updateReq);

        assertThat(updated.getTableCnName()).isEqualTo("Updated Name");
        assertThat(updated.getTableComment()).isEqualTo("Updated comment");
    }

    @Test
    @Order(4)
    @DisplayName("updateDesign: reject update when not DRAFT or REJECTED")
    void shouldRejectUpdateWhenNotDraftOrRejected() {
        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL030"));
        // Force status to PUBLISHED
        design.setStatus("PUBLISHED");
        tblDesignMapper.updateById(design);

        TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
        updateReq.setTableCnName("New Name");

        assertThatThrownBy(() -> tblDesignService.updateDesign(design.getId(), updateReq))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("仅草稿或已驳回状态可编辑");
    }

    @Test
    @Order(5)
    @DisplayName("updateDesign: REJECTED status returns to DRAFT on edit")
    void shouldReturnToDraftWhenRejectedAndEdited() {
        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL040"));
        design.setStatus("REJECTED");
        tblDesignMapper.updateById(design);

        TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
        updateReq.setTableCnName("Re-Edited");

        TblDesign updated = tblDesignService.updateDesign(design.getId(), updateReq);

        assertThat(updated.getStatus()).isEqualTo("DRAFT");
    }

    // ============================================================
    // Seam 10: listDesigns(keyword, status)
    // ============================================================

    @Test
    @Order(6)
    @DisplayName("listDesigns: filter by keyword across name and code fields")
    void shouldListByKeyword() {
        tblDesignService.createDesign(buildCreateRequest("TBL100"));
        TblDesign d2 = tblDesignService.createDesign(buildCreateRequest("TBL101"));
        // Update cn name for search
        d2.setTableCnName("Special Design");
        tblDesignMapper.updateById(d2);

        List<TblDesign> results = (List<TblDesign>) tblDesignService.listDesigns("Special", null, null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTableCode()).isEqualTo("TBL101");
    }

    @Test
    @Order(7)
    @DisplayName("listDesigns: filter by status")
    void shouldListByStatus() {
        tblDesignService.createDesign(buildCreateRequest("TBL110"));
        TblDesign d2 = tblDesignService.createDesign(buildCreateRequest("TBL111"));
        d2.setStatus("PUBLISHED");
        tblDesignMapper.updateById(d2);

        List<TblDesign> results = (List<TblDesign>) tblDesignService.listDesigns(null, "PUBLISHED", null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getStatus()).isEqualTo("PUBLISHED");
    }

    // ============================================================
    // Seam 11: addFields(designId, fields)
    // ============================================================

    @Test
    @Order(8)
    @DisplayName("addFields: add fields and auto-increment sort order")
    void shouldAddFieldsWithAutoSort() {
        createDataItem("DI100", "field_a", "VARCHAR(50)", "VARCHAR(50)");
        createDataItem("DI101", "field_b", "INT", "INT");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL200"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI100", "field_a", "Field A", "VARCHAR(50)"));
        fields.add(buildFieldRequest("DI101", "field_b", "Field B", "INT"));

        List<TblField> added = tblDesignService.addFields(design.getId(), fields);

        assertThat(added).hasSize(2);
        assertThat(added.get(0).getSortOrder()).isEqualTo(1);
        assertThat(added.get(1).getSortOrder()).isEqualTo(2);
    }

    @Test
    @Order(9)
    @DisplayName("addFields: skip duplicate item code")
    void shouldSkipDuplicateField() {
        createDataItem("DI200", "dup_field", "VARCHAR(50)", "VARCHAR(50)");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL210"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI200", "dup_field", "Dup Field", "VARCHAR(50)"));
        tblDesignService.addFields(design.getId(), fields);

        // Try adding same data item again
        List<TblField> added = tblDesignService.addFields(design.getId(), fields);

        assertThat(added).isEmpty(); // skipped duplicate
        List<TblField> allFields = tblDesignService.getFields(design.getId());
        assertThat(allFields).hasSize(1);
    }

    // ============================================================
    // Seam 12: updateField(designId, fieldId, request)
    // ============================================================

    @Test
    @Order(10)
    @DisplayName("updateField: update configurable field properties")
    void shouldUpdateFieldProperties() {
        createDataItem("DI300", "config_field", "VARCHAR(100)", "VARCHAR(100)");
        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL300"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI300", "config_field", "Config Field", "VARCHAR(100)"));
        List<TblField> added = tblDesignService.addFields(design.getId(), fields);
        Long fieldId = added.get(0).getId();

        FieldRequest updateReq = new FieldRequest();
        updateReq.setIsPrimaryKey("Y");
        updateReq.setIsNullable("N");
        updateReq.setDefaultValue("0");

        TblField updated = tblDesignService.updateField(design.getId(), fieldId, updateReq);

        assertThat(updated.getIsPrimaryKey()).isEqualTo("Y");
        assertThat(updated.getIsNullable()).isEqualTo("N");
        assertThat(updated.getDefaultValue()).isEqualTo("0");
    }

    // ============================================================
    // Seam 13: deleteField(designId, fieldId)
    // ============================================================

    @Test
    @Order(11)
    @DisplayName("deleteField: remove a field from table")
    void shouldDeleteField() {
        createDataItem("DI400", "del_field", "VARCHAR(50)", "VARCHAR(50)");
        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL400"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI400", "del_field", "Del Field", "VARCHAR(50)"));
        List<TblField> added = tblDesignService.addFields(design.getId(), fields);
        Long fieldId = added.get(0).getId();

        tblDesignService.deleteField(design.getId(), fieldId);

        List<TblField> remaining = tblDesignService.getFields(design.getId());
        assertThat(remaining).isEmpty();
    }

    // ============================================================
    // Seam 14: moveField(designId, fieldId, direction)
    // ============================================================

    @Test
    @Order(12)
    @DisplayName("moveField: move field up swaps sort order")
    void shouldMoveFieldUp() {
        createDataItem("DI500", "first", "VARCHAR(50)", "VARCHAR(50)");
        createDataItem("DI501", "second", "VARCHAR(50)", "VARCHAR(50)");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL500"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI500", "first", "First", "VARCHAR(50)"));
        fields.add(buildFieldRequest("DI501", "second", "Second", "VARCHAR(50)"));
        List<TblField> added = tblDesignService.addFields(design.getId(), fields);

        Long secondId = added.get(1).getId();
        tblDesignService.moveField(design.getId(), secondId, "up");

        List<TblField> reordered = tblDesignService.getFields(design.getId());
        assertThat(reordered.get(0).getId()).isEqualTo(secondId); // now first
    }

    @Test
    @Order(13)
    @DisplayName("moveField: move field down swaps sort order")
    void shouldMoveFieldDown() {
        createDataItem("DI600", "first", "VARCHAR(50)", "VARCHAR(50)");
        createDataItem("DI601", "second", "VARCHAR(50)", "VARCHAR(50)");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL600"));

        List<FieldRequest> fields = new ArrayList<>();
        fields.add(buildFieldRequest("DI600", "first", "First", "VARCHAR(50)"));
        fields.add(buildFieldRequest("DI601", "second", "Second", "VARCHAR(50)"));
        List<TblField> added = tblDesignService.addFields(design.getId(), fields);

        Long firstId = added.get(0).getId();
        tblDesignService.moveField(design.getId(), firstId, "down");

        List<TblField> reordered = tblDesignService.getFields(design.getId());
        assertThat(reordered.get(1).getId()).isEqualTo(firstId); // now second
    }

    // ============================================================
    // Seam 15: generateDDL(designId, dbType)
    // ============================================================

    @Test
    @Order(14)
    @DisplayName("generateDDL: generate MySQL DDL with primary key and comments")
    void shouldGenerateMySQLDDL() {
        createDataItem("DI700", "cust_id", "CHAR(18)", "CHAR(18)");
        createDataItem("DI701", "cust_name", "VARCHAR(80)", "VARCHAR(80)");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL700"));

        List<FieldRequest> fields = new ArrayList<>();
        FieldRequest pkField = buildFieldRequest("DI700", "cust_id", "Customer ID", "CHAR(18)");
        pkField.setIsPrimaryKey("Y");
        pkField.setIsNullable("N");
        fields.add(pkField);

        FieldRequest nameField = buildFieldRequest("DI701", "cust_name", "Customer Name", "VARCHAR(80)");
        nameField.setIsNullable("Y");
        fields.add(nameField);

        tblDesignService.addFields(design.getId(), fields);

        String ddl = tblDesignService.generateDDL(design.getId(), "MYSQL");

        assertThat(ddl).contains("CREATE TABLE");
        assertThat(ddl).contains("`cust_id`");
        assertThat(ddl).contains("PRIMARY KEY");
        assertThat(ddl).contains("COMMENT 'Customer ID'");
        assertThat(ddl).contains("ENGINE=InnoDB");
    }

    @Test
    @Order(15)
    @DisplayName("generateDDL: generate Oracle DDL with separate comments")
    void shouldGenerateOracleDDL() {
        createDataItem("DI800", "cust_id", "CHAR(18)", "CHAR(18)");

        TblDesign design = tblDesignService.createDesign(buildCreateRequest("TBL800"));
        design.setDbType("ORACLE");
        tblDesignMapper.updateById(design);

        List<FieldRequest> fields = new ArrayList<>();
        FieldRequest pkField = buildFieldRequest("DI800", "cust_id", "Customer ID", "CHAR(18)");
        pkField.setIsPrimaryKey("Y");
        pkField.setIsNullable("N");
        fields.add(pkField);

        tblDesignService.addFields(design.getId(), fields);

        String ddl = tblDesignService.generateDDL(design.getId(), "ORACLE");

        assertThat(ddl).contains("CREATE TABLE");
        assertThat(ddl).contains("CUST_ID");
        assertThat(ddl).contains("COMMENT ON COLUMN");
        assertThat(ddl).contains("PRIMARY KEY");
    }
}
