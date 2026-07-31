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
 * 表索引
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("tbl_index")
public class TblIndex implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联表设计ID
     */
    @TableField("table_design_id")
    private Long tableDesignId;

    /**
     * 索引名称
     */
    @TableField("index_name")
    private String indexName;

    /**
     * 索引类型(NORMAL/UNIQUE)
     */
    @TableField("index_type")
    private String indexType;

    /**
     * 索引字段列表
     */
    @TableField("field_list")
    private String fieldList;
}
