package com.ccb.slogan;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.controller.HomeController;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class HomeControllerTest {

    @Autowired
    private HomeController homeController;

    @Test
    @DisplayName("stats: 返回数据包含 apis 和 pendingApis")
    void shouldReturnApiStats() {
        Result<Map<String, Object>> result = homeController.stats();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).containsKey("apis");
        assertThat(result.getData()).containsKey("pendingApis");
        assertThat(result.getData()).containsKey("dataItems");
        assertThat(result.getData()).containsKey("tables");
    }
}
