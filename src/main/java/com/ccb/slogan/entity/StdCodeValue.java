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
 * 码值
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("std_code_value")
public class StdCodeValue implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 域编号
     */
    @TableField("domain_code")
    private String domainCode;

    /**
     * 域中文名称
     */
    @TableField("domain_cn_name")
    private String domainCnName;

    /**
     * 代码取值
     */
    @TableField("code_value")
    private String codeValue;

    /**
     * 代码中文名称
     */
    @TableField("code_cn_name")
    private String codeCnName;

    /**
     * 代码英文简称
     */
    @TableField("code_en_short")
    private String codeEnShort;

    /**
     * 代码英文翻译
     */
    @TableField("code_en_translation")
    private String codeEnTranslation;
}
