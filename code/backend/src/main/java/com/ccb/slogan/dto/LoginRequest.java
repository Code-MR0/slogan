package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /** 用户选择的当前角色，用于多角色用户指定本次登录使用的角色 */
    private String currentRole;
}
