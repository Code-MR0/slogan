package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("api_design_version")
public class ApiDesignVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联接口设计ID */
    private Long apiDesignId;

    /** 版本号 */
    private String version;

    /** 设计JSON快照 */
    private String snapshotJson;

    /** 创建时间 */
    private LocalDateTime createdTime;
}
