package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统用户
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("sys_user")
public class SysUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码(BCrypt)
     */
    @TableField("password")
    private String password;

    /**
     * 姓名
     */
    @TableField("name")
    private String name;

    /**
     * 所属系统
     */
    @TableField("system_id")
    private String systemId;

    /**
     * 角色(逗号分隔)
     */
    @TableField("roles")
    private String roles;

    /**
     * 默认角色
     */
    @TableField("default_role")
    private String defaultRole;

    /**
     * 是否启用
     */
    @TableField("enabled")
    private Boolean enabled;

    @TableField("created_time")
    private LocalDateTime createdTime;
}
