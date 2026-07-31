package com.ccb.slogan.dto;

import lombok.Data;

import java.util.List;

@Data
public class TableDesignUpdateRequest {
    private String schemaName;
    private String tableEnName;
    private String tableCnName;
    private String dbType;
    private String tableComment;
}
