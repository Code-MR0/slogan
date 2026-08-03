package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SwitchRoleRequest {

    @NotBlank(message = "角色不能为空")
    private String role;
}
