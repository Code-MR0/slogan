package com.ccb.slogan.service;

import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.ApiDesignUpdateRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.dto.TableDesignUpdateRequest;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.TblDesign;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OptimisticLockTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private ApiDesignService apiDesignService;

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

    @Test
    @Order(1)
    @DisplayName("updateDesign(TABLE): updatedTime 不一致时抛 409 业务异常")
    void shouldRejectStaleTableUpdate() {
        // 创建表
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode("TBL_LOCK_" + System.nanoTime());
        req.setTableEnName("lock_test");
        req.setTableCnName("乐观锁测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        TblDesign design = tblDesignService.createDesign(req);

        // 模拟他人已更新（+1 秒，保证秒级精度下可区分）
        TblDesign latest = tblDesignService.getById(design.getId());
        latest.setUpdatedTime(latest.getUpdatedTime().plusSeconds(1));
        tblDesignService.updateById(latest);

        // 携带旧 updatedTime 保存 → 应抛异常
        TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
        updateReq.setTableCnName("改名");
        updateReq.setUpdatedTime(design.getUpdatedTime());

        assertThatThrownBy(() -> tblDesignService.updateDesign(design.getId(), updateReq))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("数据已被他人更新");
    }

    @Test
    @Order(2)
    @DisplayName("updateDesign(TABLE): updatedTime 一致时正常保存")
    void shouldAllowFreshTableUpdate() {
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode("TBL_LOCK2_" + System.nanoTime());
        req.setTableEnName("lock_test2");
        req.setTableCnName("乐观锁测试表2");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        TblDesign design = tblDesignService.createDesign(req);

        // 用 DB 回读值（真实客户端行为: 加载详情拿到的是 DB 序列化的秒级值）
        TblDesign fresh = tblDesignService.getById(design.getId());

        TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
        updateReq.setTableCnName("正常改名");
        updateReq.setUpdatedTime(fresh.getUpdatedTime());

        TblDesign updated = tblDesignService.updateDesign(design.getId(), updateReq);
        assertThat(updated.getTableCnName()).isEqualTo("正常改名");
    }

    @Test
    @Order(3)
    @DisplayName("updateDesign(API): updatedTime 不一致时抛 409 业务异常")
    void shouldRejectStaleApiUpdate() {
        ApiDesignRequest req = new ApiDesignRequest();
        req.setServiceCode("API_LOCK_" + System.nanoTime());
        req.setServiceCnName("接口锁测试");
        req.setServiceEnName("ApiLock");
        req.setServiceVersion("V1.0");
        req.setProtocol("HTTP");
        req.setServiceCategory("组件服务");
        ApiDesign design = apiDesignService.createDesign(req);

        // 模拟他人已更新（+1 秒，保证秒级精度下可区分）
        ApiDesign latest = apiDesignService.getById(design.getId());
        latest.setUpdatedTime(latest.getUpdatedTime().plusSeconds(1));
        apiDesignService.updateById(latest);

        ApiDesignUpdateRequest updateReq = new ApiDesignUpdateRequest();
        updateReq.setServiceCnName("改名");
        updateReq.setUpdatedTime(design.getUpdatedTime());

        assertThatThrownBy(() -> apiDesignService.updateDesign(design.getId(), updateReq))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("数据已被他人更新");
    }
}
