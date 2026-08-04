package com.ccb.slogan;

import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.service.TblDesignService;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class TblDesignExportTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private com.ccb.slogan.controller.TblDesignController controller;

    @BeforeEach
    void setUp() {
        // 必须设置租户上下文，否则 createDesign 写入 system_id=NULL，
        // export() 中 getById 按租户 SYS_ADMIN 过滤查不到 → 404
        UserContextHolder.setUserId(1L);
        UserContextHolder.setUsername("test");
        UserContextHolder.setSystemId("TEST_SYS");
    }

    @AfterEach
    void tearDown() {
        UserContextHolder.clear();
    }

    @Test
    @DisplayName("export: 导出表设计不抛异常，响应是可解析的合法 xlsx（双 Sheet）")
    void shouldExportWithoutException() throws Exception {
        // Arrange — 创建测试表
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode("TBL_EXP_" + System.nanoTime());
        req.setTableEnName("test_export");
        req.setTableCnName("导出测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        TblDesign design = tblDesignService.createDesign(req);

        // Act — 调用 export
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThatCode(() -> controller.export(design.getId(), response))
                .doesNotThrowAnyException();

        // Assert — 响应内容必须是合法的 xlsx（双写拼接的损坏文件无法解析 → 暴露 bug）
        byte[] bytes = response.getContentAsByteArray();
        assertThat(bytes.length).isGreaterThan(1000);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(wb.getNumberOfSheets()).isEqualTo(2);
            assertThat(wb.getSheetName(0)).isEqualTo("库结构");
            assertThat(wb.getSheetName(1)).isEqualTo("表结构");
        }
        assertThat(response.getContentType())
                .isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }
}
