package com.ccb.slogan.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PaginationTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private ApiDesignService apiDesignService;

    @Autowired
    private SysUserService sysUserService;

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
    @DisplayName("listDesigns(TABLE): 不传分页参数返回全量 List")
    void shouldReturnAllWithoutPageParams() {
        Object result = tblDesignService.listDesigns(null, null, null, null);
        assertThat(result).isInstanceOf(List.class);
    }

    @Test
    @Order(2)
    @DisplayName("listDesigns(TABLE): 传分页参数返回 IPage")
    void shouldReturnPageWithParams() {
        Object result = tblDesignService.listDesigns(null, null, 1, 10);
        assertThat(result).isInstanceOf(IPage.class);
        IPage<?> page = (IPage<?>) result;
        assertThat(page.getSize()).isEqualTo(10);
    }

    @Test
    @Order(3)
    @DisplayName("listDesigns(API): 传分页参数返回 IPage")
    void shouldReturnApiPageWithParams() {
        ApiDesignRequest req = new ApiDesignRequest();
        req.setServiceCode("PAGE_API_" + System.nanoTime());
        req.setServiceCnName("分页接口");
        req.setServiceEnName("PageApi");
        req.setServiceVersion("V1.0");
        req.setProtocol("HTTP");
        req.setServiceCategory("组件服务");
        apiDesignService.createDesign(req);

        Object result = apiDesignService.listDesigns(null, null, 1, 10);
        assertThat(result).isInstanceOf(IPage.class);
    }

    @Test
    @Order(4)
    @DisplayName("listUsers(SysUser): 传分页参数返回 IPage")
    void shouldReturnUserPageWithParams() {
        Object result = sysUserService.listUsers(1, 10);
        assertThat(result).isInstanceOf(IPage.class);
    }

    @Test
    @Order(5)
    @DisplayName("listUsers(SysUser): 不传分页参数返回全量 List")
    void shouldReturnAllUsersWithoutParams() {
        Object result = sysUserService.listUsers(null, null);
        assertThat(result).isInstanceOf(List.class);
    }
}
