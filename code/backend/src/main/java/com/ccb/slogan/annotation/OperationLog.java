package com.ccb.slogan.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    /** 操作对象类型: TABLE / API */
    String targetType();
    /** 操作类型: 创建 / 编辑 / 提交审核 / 审核通过 / 驳回 / 回滚 / 导出 */
    String operationType();
}
