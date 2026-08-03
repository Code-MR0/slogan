package com.ccb.slogan.dto;

import lombok.Data;

@Data
public class ApiDesignUpdateRequest {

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
