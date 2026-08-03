package com.ccb.slogan.dto;

import lombok.Data;

@Data
public class FieldRequest {

    /** 数据项编号 */
    private String itemCode;

    /** 字段英文名（从数据项带出） */
    private String fieldEnName;

    /** 字段中文名（从数据项带出） */
    private String fieldCnName;

    /** 数据格式（从数据项带出） */
    private String dataFormat;

    /** 是否主键 */
    private String isPrimaryKey;

    /** 是否允许为空 */
    private String isNullable;

    /** 缺省值 */
    private String defaultValue;

    /** 备注 */
    private String remark;

    /** 安全分级 */
    private String securityLevel;

    /** 排序序号 */
    private Integer sortOrder;
}
