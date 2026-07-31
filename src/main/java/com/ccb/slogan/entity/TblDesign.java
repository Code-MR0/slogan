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
 * 数据库表设计
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("tbl_design")
public class TblDesign implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 库表编号
     */
    @TableField("table_code")
    private String tableCode;

    /**
     * 模式名
     */
    @TableField("schema_name")
    private String schemaName;

    /**
     * 表英文名
     */
    @TableField("table_en_name")
    private String tableEnName;

    /**
     * 表中文名
     */
    @TableField("table_cn_name")
    private String tableCnName;

    /**
     * 所属系统
     */
    @TableField("system_id")
    private String systemId;

    /**
     * 数据库类型
     */
    @TableField("db_type")
    private String dbType;

    /**
     * 表注释
     */
    @TableField("table_comment")
    private String tableComment;

    /**
     * 状态(DRAFT/PENDING/PUBLISHED/REJECTED)
     */
    @TableField("status")
    private String status;

    /**
     * 版本号
     */
    @TableField("version")
    private String version;

    /**
     * 创建人ID
     */
    @TableField("creator_id")
    private Long creatorId;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField("updated_time")
    private LocalDateTime updatedTime;
}
