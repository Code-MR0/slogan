package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class UserCreateRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "所属系统不能为空")
    private String systemId;

    @NotEmpty(message = "角色不能为空")
    private List<String> roles;

    /** 默认角色 */
    private String defaultRole;
}
