package com.ccb.slogan.dto;

import lombok.Data;

import java.time.LocalDateTime;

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
    /** 乐观锁: 客户端加载时的 updatedTime，用于检测并发编辑 */
    private LocalDateTime updatedTime;
}
