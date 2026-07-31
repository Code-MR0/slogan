package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("api_message_field")
public class ApiMessageField {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联接口设计ID */
    private Long apiDesignId;

    /** 父字段ID (NULL=顶级字段) */
    private Long parentId;

    /** 报文类型: REQUEST/RESPONSE */
    private String messageType;

    /** 字段类型: SCALAR/ARRAY/OBJECT */
    private String fieldType;

    /** 数据项编号 (仅SCALAR类型有值) */
    private String itemCode;

    /** 栏位项目名称 (字段英文名) */
    private String fieldEnName;

    /** 中文名称 */
    private String fieldCnName;

    /** 报文数据类型 (XML) */
    private String xmlDataType;

    /** 报文数据长度 (XML) */
    private Integer xmlDataLength;

    /** 是否必须: Y/N */
    private String isRequired;

    /** 数据项说明 */
    private String description;

    /** 排序序号 (支持多级编号如 5.3.1) */
    private String sortOrder;

    /** 嵌套层级: 0=根级,1=二级 */
    private Integer level;

    /** 来源表ID (引用表字段时记录) */
    private Long sourceTableId;
}
