package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "健康检查")
@RestController
public class HealthController {

    @ApiOperation("健康检查")
    @GetMapping("/api/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> info = new HashMap<>();
        info.put("status", "UP");
        info.put("time", LocalDateTime.now().toString());
        info.put("version", "1.0.0");
        return Result.success(info);
    }
}
