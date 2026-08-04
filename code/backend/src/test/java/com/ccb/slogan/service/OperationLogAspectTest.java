package com.ccb.slogan.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.OperationLog;
import com.ccb.slogan.mapper.OperationLogMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class OperationLogAspectTest {

    @Autowired
    private ApiDesignService apiDesignService;

    @Autowired
    private OperationLogMapper operationLogMapper;

    @BeforeEach
    void setUp() {
        // 模拟 JWT Filter 设置的用户上下文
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
    void shouldRecordCreateOperationLog() {
        // RED: @OperationLog 注解 + 切面还不存在，此测试期望创建后自动记录日志
        ApiDesignRequest req = new ApiDesignRequest();
        req.setServiceCode("TEST_OPLOG_" + System.nanoTime());
        req.setServiceCnName("操作日志测试");
        req.setServiceEnName("OpLogTest");
        req.setServiceVersion("V1.0");
        req.setProtocol("HTTP");
        req.setServiceCategory("组件服务");

        ApiDesign design = apiDesignService.createDesign(req);

        List<OperationLog> logs = operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>()
                        .eq(OperationLog::getTargetType, "API")
                        .eq(OperationLog::getTargetId, design.getId())
                        .orderByDesc(OperationLog::getOperatedTime));

        assertFalse(logs.isEmpty(), "创建接口后应自动记录操作日志");
        assertEquals("创建", logs.get(0).getOperationType());
    }
}
