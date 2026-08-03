package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ApiDesignRequest {

    @NotBlank(message = "服务码不能为空")
    private String serviceCode;

    private String serviceCnName;
    private String serviceEnName;
    private String serviceVersion;
    private String componentCode;
    private String serviceCategory;
    private String protocol;
    private Integer priority;
    private Integer flowControl;
    private String reversible;
    private String available;
    private String description;
}
