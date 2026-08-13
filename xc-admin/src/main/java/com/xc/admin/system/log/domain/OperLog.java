package com.xc.admin.system.log.domain;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 记录一次会改数据的管理操作。businessType：1新增 2修改 3删除。
 * 查询不要加。切面会写入请求参数和返回参数。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperLog {

    String title();

    int businessType() default 0;
}
