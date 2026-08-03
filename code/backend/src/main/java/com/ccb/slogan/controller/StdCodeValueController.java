package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.StdCodeValue;
import com.ccb.slogan.service.StdCodeValueService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Api(tags = "码值管理")
@RestController
@RequestMapping("/api/code-values")
@RequiredArgsConstructor
public class StdCodeValueController {

    private final StdCodeValueService stdCodeValueService;

    @ApiOperation("搜索码值")
    @GetMapping("/search")
    public Result<List<StdCodeValue>> search(
            @ApiParam("域名称") @RequestParam(required = false) String domainName,
            @ApiParam("代码取值") @RequestParam(required = false) String codeValue,
            @ApiParam("代码中文名称") @RequestParam(required = false) String codeName) {
        return Result.success(stdCodeValueService.search(domainName, codeValue, codeName));
    }

    @ApiOperation("按域编号获取码值列表")
    @GetMapping("/by-domain")
    public Result<List<StdCodeValue>> getByDomainCode(@RequestParam String domainCode) {
        return Result.success(stdCodeValueService.getByDomainCode(domainCode));
    }

    @ApiOperation("Excel 导入码值")
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Map<String, Object>> importCodeValues(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "文件不能为空");
        }
        try {
            Map<String, Object> result = stdCodeValueService.importFromExcel(file.getInputStream());
            return Result.success(result);
        } catch (Exception e) {
            log.error("导入码值失败", e);
            return Result.error(400, "导入失败: " + e.getMessage());
        }
    }
}
