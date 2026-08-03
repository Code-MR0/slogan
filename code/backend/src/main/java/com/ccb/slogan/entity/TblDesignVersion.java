package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 表设计版本快照
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("tbl_design_version")
public class TblDesignVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联表设计ID
     */
    @TableField("table_design_id")
    private Long tableDesignId;

    /**
     * 版本号
     */
    @TableField("version")
    private String version;

    /**
     * 设计JSON快照
     */
    @TableField("snapshot_json")
    private String snapshotJson;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;
}
