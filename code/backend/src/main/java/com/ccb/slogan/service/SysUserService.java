package com.ccb.slogan.service;

import com.ccb.slogan.dto.UserCreateRequest;
import com.ccb.slogan.dto.UserUpdateRequest;
import com.ccb.slogan.entity.SysUser;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface SysUserService extends IService<SysUser> {

    /** 创建用户 */
    SysUser createUser(UserCreateRequest request);

    /** 更新用户 */
    SysUser updateUser(Long id, UserUpdateRequest request);

    /** 删除用户 */
    void deleteUser(Long id);

    /** 获取用户列表 */
    /** 用户列表；pageNum/pageSize 为 null 时返回全量 List，否则返回 IPage */
    Object listUsers(Integer pageNum, Integer pageSize);

    /** 根据ID获取用户 */
    SysUser getUserById(Long id);
}
