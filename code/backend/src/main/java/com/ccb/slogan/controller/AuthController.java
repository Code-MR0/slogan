package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.dto.LoginRequest;
import com.ccb.slogan.dto.LoginResponse;
import com.ccb.slogan.dto.SwitchRoleRequest;
import com.ccb.slogan.entity.SysUser;
import com.ccb.slogan.mapper.SysUserMapper;
import com.ccb.slogan.security.JwtTokenProvider;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Api(tags = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
                        .eq(SysUser::getEnabled, true)
        );

        if (user == null) {
            return Result.error(401, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        List<String> roleList = Arrays.stream(user.getRoles().split(","))
                .filter(s -> !s.isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());

        // 确定当前角色：优先使用请求中指定的角色，其次使用默认角色，最后取第一个
        String currentRole = request.getCurrentRole();
        if (currentRole == null || currentRole.isEmpty()) {
            currentRole = user.getDefaultRole();
        }
        if (currentRole == null || currentRole.isEmpty() || !roleList.contains(currentRole)) {
            currentRole = roleList.isEmpty() ? "developer" : roleList.get(0);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), currentRole);

        LoginResponse response = LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .systemId(user.getSystemId())
                .roles(roleList)
                .currentRole(currentRole)
                .build();

        log.info("用户 {} 以角色 {} 登录成功", user.getUsername(), currentRole);
        return Result.success(response);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public Result<LoginResponse> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtTokenProvider.getUsernameFromToken(token);
        String currentRole = jwtTokenProvider.getCurrentRoleFromToken(token);

        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getEnabled, true)
        );

        if (user == null) {
            return Result.error(401, "用户不存在");
        }

        List<String> roleList = Arrays.stream(user.getRoles().split(","))
                .filter(s -> !s.isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());

        LoginResponse response = LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .systemId(user.getSystemId())
                .roles(roleList)
                .currentRole(currentRole)
                .build();

        return Result.success(response);
    }

    @ApiOperation("切换当前角色")
    @PostMapping("/switch-role")
    public Result<LoginResponse> switchRole(@RequestHeader("Authorization") String authHeader,
                                            @Valid @RequestBody SwitchRoleRequest request) {
        String token = authHeader.substring(7);
        String username = jwtTokenProvider.getUsernameFromToken(token);
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getEnabled, true)
        );

        if (user == null) {
            return Result.error(401, "用户不存在");
        }

        List<String> roleList = Arrays.stream(user.getRoles().split(","))
                .filter(s -> !s.isEmpty())
                .map(String::trim)
                .collect(Collectors.toList());

        if (!roleList.contains(request.getRole())) {
            return Result.error(400, "用户未拥有该角色: " + request.getRole());
        }

        String newToken = jwtTokenProvider.generateToken(userId, username, request.getRole());

        LoginResponse response = LoginResponse.builder()
                .token(newToken)
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .systemId(user.getSystemId())
                .roles(roleList)
                .currentRole(request.getRole())
                .build();

        return Result.success(response);
    }
}
