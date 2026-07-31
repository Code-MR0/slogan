package com.ccb.slogan.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserUpdateRequest {

    private String name;
    private String systemId;
    private List<String> roles;
    private String defaultRole;
    private Boolean enabled;
    /** 修改密码时填写，为空则不修改密码 */
    private String password;
}
