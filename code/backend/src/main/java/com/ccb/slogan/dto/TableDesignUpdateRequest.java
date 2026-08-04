package com.ccb.slogan.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TableDesignUpdateRequest {
    private String schemaName;
    private String tableEnName;
    private String tableCnName;
    private String dbType;
    private String tableComment;
    /** 乐观锁: 客户端加载时的 updatedTime，用于检测并发编辑 */
    private LocalDateTime updatedTime;
}
