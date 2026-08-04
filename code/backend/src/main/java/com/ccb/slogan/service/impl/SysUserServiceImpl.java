package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.dto.UserCreateRequest;
import com.ccb.slogan.dto.UserUpdateRequest;
import com.ccb.slogan.entity.SysUser;
import com.ccb.slogan.mapper.SysUserMapper;
import com.ccb.slogan.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public SysUser createUser(UserCreateRequest request) {
        // 检查用户名唯一性
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在: " + request.getUsername());
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setSystemId(request.getSystemId());
        user.setRoles(String.join(",", request.getRoles()));
        user.setDefaultRole(request.getDefaultRole() != null ? request.getDefaultRole()
                : (request.getRoles().isEmpty() ? "developer" : request.getRoles().get(0)));
        user.setEnabled(true);

        baseMapper.insert(user);
        log.info("创建用户: {} (角色: {})", user.getUsername(), user.getRoles());
        return user;
    }

    @Override
    @Transactional
    public SysUser updateUser(Long id, UserUpdateRequest request) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getSystemId() != null) {
            user.setSystemId(request.getSystemId());
        }
        if (request.getRoles() != null) {
            user.setRoles(String.join(",", request.getRoles()));
        }
        if (request.getDefaultRole() != null) {
            user.setDefaultRole(request.getDefaultRole());
        }
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        baseMapper.updateById(user);
        log.info("更新用户: {} (ID={})", user.getUsername(), user.getId());
        return user;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        baseMapper.deleteById(id);
        log.info("删除用户: {} (ID={})", user.getUsername(), id);
    }

    @Override
    public Object listUsers(Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getCreatedTime);
        // 向后兼容: 不传分页参数时返回全量 List
        if (pageNum == null || pageSize == null) {
            return baseMapper.selectList(wrapper);
        }
        // 传了分页参数时返回 IPage
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
}
