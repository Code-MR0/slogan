package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 表字段
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("tbl_field")
public class TblField implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联表设计ID
     */
    @TableField("table_design_id")
    private Long tableDesignId;

    /**
     * 数据项编号
     */
    @TableField("item_code")
    private String itemCode;

    /**
     * 字段英文名
     */
    @TableField("field_en_name")
    private String fieldEnName;

    /**
     * 字段中文名
     */
    @TableField("field_cn_name")
    private String fieldCnName;

    /**
     * 数据格式
     */
    @TableField("data_format")
    private String dataFormat;

    /**
     * 是否主键
     */
    @TableField("is_primary_key")
    private String isPrimaryKey;

    /**
     * 是否允许为空
     */
    @TableField("is_nullable")
    private String isNullable;

    /**
     * 缺省值
     */
    @TableField("default_value")
    private String defaultValue;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 安全分级
     */
    @TableField("security_level")
    private String securityLevel;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    private Integer sortOrder;
}
