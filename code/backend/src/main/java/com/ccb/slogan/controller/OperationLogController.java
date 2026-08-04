package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.OperationLog;
import com.ccb.slogan.service.OperationLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 操作日志 前端控制器
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Api(tags = "操作日志")
@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    @ApiOperation("操作日志列表")
    @GetMapping
    public Result<IPage<OperationLog>> list(
            @ApiParam("对象类型") @RequestParam(required = false) String targetType,
            @ApiParam("对象ID") @RequestParam(required = false) Long targetId,
            @ApiParam("操作类型") @RequestParam(required = false) String operationType,
            @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "20") int pageSize) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        // S3: 默认仅返回当前用户自己的操作日志（operation_log 无 system_id，无法按租户过滤）
        Long currentUserId = com.ccb.slogan.config.UserContextHolder.getUserId();
        if (currentUserId != null) {
            wrapper.eq(OperationLog::getOperatorId, currentUserId);
        }
        if (StringUtils.hasText(targetType)) {
            wrapper.eq(OperationLog::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(OperationLog::getTargetId, targetId);
        }
        if (StringUtils.hasText(operationType)) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        wrapper.orderByDesc(OperationLog::getOperatedTime);
        return Result.success(operationLogService.page(page, wrapper));
    }
}
