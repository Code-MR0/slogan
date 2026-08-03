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
 * 标准数据项
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("std_data_item")
public class StdDataItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 数据项编号
     */
    @TableField("item_code")
    private String itemCode;

    /**
     * 数据项分类
     */
    @TableField("category")
    private String category;

    /**
     * 信息大类
     */
    @TableField("major_class")
    private String majorClass;

    /**
     * 信息小类
     */
    @TableField("minor_class")
    private String minorClass;

    /**
     * 英文简称
     */
    @TableField("en_short_name")
    private String enShortName;

    /**
     * 中文名称
     */
    @TableField("cn_name")
    private String cnName;

    /**
     * 英文名称
     */
    @TableField("en_name")
    private String enName;

    /**
     * 业务目的
     */
    @TableField("business_purpose")
    private String businessPurpose;

    /**
     * 业务定义
     */
    @TableField("business_definition")
    private String businessDefinition;

    /**
     * 数据类别(数值类/编码类/日期类/文本类)
     */
    @TableField("data_category")
    private String dataCategory;

    /**
     * 数据格式
     */
    @TableField("data_format")
    private String dataFormat;

    /**
     * 有效域值
     */
    @TableField("valid_domain_value")
    private String validDomainValue;

    /**
     * 域编号
     */
    @TableField("domain_code")
    private String domainCode;

    /**
     * 域中文名
     */
    @TableField("domain_cn_name")
    private String domainCnName;

    /**
     * COBOL数据格式
     */
    @TableField("cobol_format")
    private String cobolFormat;

    /**
     * C数据格式
     */
    @TableField("c_format")
    private String cFormat;

    /**
     * JAVA数据格式
     */
    @TableField("java_format")
    private String javaFormat;

    /**
     * ORACLE数据格式
     */
    @TableField("oracle_format")
    private String oracleFormat;

    /**
     * MYSQL数据格式
     */
    @TableField("mysql_format")
    private String mysqlFormat;

    /**
     * 报文数据类型(XML)
     */
    @TableField("xml_data_type")
    private String xmlDataType;

    /**
     * 报文数据长度(XML)
     */
    @TableField("xml_data_length")
    private Integer xmlDataLength;

    /**
     * 状态(Y有效/N停用)
     */
    @TableField("status")
    private String status;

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
