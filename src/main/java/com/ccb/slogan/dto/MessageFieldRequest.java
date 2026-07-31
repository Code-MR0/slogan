package com.ccb.slogan.dto;

import lombok.Data;

@Data
public class MessageFieldRequest {

    /** 父字段ID (NULL=顶级) */
    private Long parentId;

    /** 报文类型: REQUEST/RESPONSE */
    private String messageType;

    /** 字段类型: SCALAR/ARRAY/OBJECT */
    private String fieldType;

    /** 数据项编号 (SCALAR类型必填) */
    private String itemCode;

    /** 字段英文名 (ARRAY/OBJECT类型手动输入，SCALAR类型从数据项带出) */
    private String fieldEnName;

    /** 字段中文名 */
    private String fieldCnName;

    /** 报文数据类型 */
    private String xmlDataType;

    /** 报文数据长度 */
    private Integer xmlDataLength;

    /** 是否必须: Y/N */
    private String isRequired;

    /** 数据项说明 */
    private String description;

    /** 来源表ID (引用表字段时记录) */
    private Long sourceTableId;
}
