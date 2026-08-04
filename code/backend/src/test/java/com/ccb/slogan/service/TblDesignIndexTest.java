package com.ccb.slogan.service;

import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblIndex;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TblDesignIndexTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private TblIndexService tblIndexService;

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

    private TblDesign createTestTable(String code) {
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode(code + "_" + System.nanoTime());
        req.setTableEnName("test_index");
        req.setTableCnName("索引测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        return tblDesignService.createDesign(req);
    }

    @Test
    @Order(1)
    @DisplayName("generateDDL: MySQL DDL 包含普通索引和唯一索引")
    void shouldIncludeIndexInMysqlDDL() {
        TblDesign design = createTestTable("TBL_IDX");

        // 添加普通索引 + 唯一索引
        TblIndex normal = new TblIndex();
        normal.setTableDesignId(design.getId());
        normal.setIndexName("idx_cst_id");
        normal.setIndexType("NORMAL");
        normal.setFieldList("[\"cst_id\"]");
        tblIndexService.save(normal);

        TblIndex unique = new TblIndex();
        unique.setTableDesignId(design.getId());
        unique.setIndexName("uk_code");
        unique.setIndexType("UNIQUE");
        unique.setFieldList("[\"code\"]");
        tblIndexService.save(unique);

        String ddl = tblDesignService.generateDDL(design.getId(), "MYSQL");
        assertThat(ddl).contains("idx_cst_id");
        assertThat(ddl).contains("uk_code");
        assertThat(ddl).contains("KEY");
        assertThat(ddl).contains("UNIQUE");
    }

    @Test
    @Order(2)
    @DisplayName("generateDDL: Oracle DDL 生成独立 CREATE INDEX 语句")
    void shouldIncludeIndexInOracleDDL() {
        TblDesign design = createTestTable("TBL_IDX_O");
        design.setDbType("ORACLE");
        tblDesignService.updateById(design);

        TblIndex idx = new TblIndex();
        idx.setTableDesignId(design.getId());
        idx.setIndexName("idx_cst_id");
        idx.setIndexType("NORMAL");
        idx.setFieldList("[\"cst_id\"]");
        tblIndexService.save(idx);

        String ddl = tblDesignService.generateDDL(design.getId(), "ORACLE");
        assertThat(ddl).contains("CREATE INDEX idx_cst_id");
    }

    @Test
    @Order(3)
    @DisplayName("generateDDL: 无索引时不生成索引语句")
    void shouldNotIncludeIndexWithoutConfig() {
        TblDesign design = createTestTable("TBL_NOIDX");

        String ddl = tblDesignService.generateDDL(design.getId(), "MYSQL");
        assertThat(ddl).doesNotContain("KEY idx");
        assertThat(ddl).doesNotContain("UNIQUE KEY");
    }

    @Test
    @Order(4)
    @DisplayName("generateDDL: 最后字段为唯一主键时 DDL 合法（逗号逻辑）")
    void shouldGenerateValidDDLWhenLastFieldIsPk() {
        TblDesign design = createTestTable("TBL_PK_LAST");

        // 添加字段，最后一个字段为主键
        com.ccb.slogan.dto.FieldRequest f1 = new com.ccb.slogan.dto.FieldRequest();
        f1.setItemCode("ITEM_A");
        f1.setFieldEnName("col_a");
        f1.setFieldCnName("字段A");
        f1.setIsPrimaryKey("N");
        f1.setIsNullable("Y");
        f1.setDataFormat("VARCHAR(50)");

        com.ccb.slogan.dto.FieldRequest f2 = new com.ccb.slogan.dto.FieldRequest();
        f2.setItemCode("ITEM_B");
        f2.setFieldEnName("id");
        f2.setFieldCnName("主键字段");
        f2.setIsPrimaryKey("Y");
        f2.setIsNullable("N");
        f2.setDataFormat("BIGINT");

        tblDesignService.addFields(design.getId(), java.util.Arrays.asList(f1, f2));

        String ddl = tblDesignService.generateDDL(design.getId(), "MYSQL");
        // 最后字段行(id)后必须有逗号再接 PRIMARY KEY（F3 修复验证）
        assertThat(ddl).contains("`id` BIGINT NOT NULL COMMENT '主键字段',");
        assertThat(ddl).contains("PRIMARY KEY (`id`)");
    }
}
