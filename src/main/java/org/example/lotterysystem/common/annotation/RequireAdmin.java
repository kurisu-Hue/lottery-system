package org.example.lotterysystem.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记只有管理员能调用的接口
 * <p>
 * 由 LoginInterceptor 统一校验，普通用户访问会返回 403。
 * 可以标在方法上，也可以标在 Controller 类上（整个类都要求管理员）。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireAdmin {

    /** 无权限时返回给前端的提示 */
    String value() default "无权限访问，仅管理员可操作";
}
