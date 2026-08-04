package com.ccb.slogan.controller;

import com.ccb.slogan.common.Result;
import com.ccb.slogan.dto.UserCreateRequest;
import com.ccb.slogan.dto.UserUpdateRequest;
import com.ccb.slogan.entity.SysUser;
import com.ccb.slogan.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @ApiOperation("用户列表")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> list(
            @ApiParam("页码") @RequestParam(required = false) Integer pageNum,
            @ApiParam("每页条数") @RequestParam(required = false) Integer pageSize) {
        return Result.success(sysUserService.listUsers(pageNum, pageSize));
    }

    @ApiOperation("用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(sysUserService.getUserById(id));
    }

    @ApiOperation("创建用户")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<SysUser> create(@Valid @RequestBody UserCreateRequest request) {
        return Result.success(sysUserService.createUser(request));
    }

    @ApiOperation("更新用户")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<SysUser> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return Result.success(sysUserService.updateUser(id, request));
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.success();
    }
}
