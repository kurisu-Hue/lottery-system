package org.example.lotterysystem.common.interceptor;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.lotterysystem.common.Util.JWTUtil;
import org.example.lotterysystem.common.Util.JacksonUtil;
import org.example.lotterysystem.common.annotation.RequireAdmin;
import org.example.lotterysystem.common.context.LoginContext;
import org.example.lotterysystem.common.context.LoginUser;
import org.example.lotterysystem.common.pojo.CommonResult;
import org.example.lotterysystem.service.enums.UserIdentityEnum;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 登录 + 角色校验
 * <p>
 * 1. 解析 user_token，失败返回 401
 * 2. 把 userId / identity 放进 LoginContext，业务层可直接取用
 * 3. 接口（或 Controller 类）标了 @RequireAdmin 时，非管理员返回 403
 */
@Component
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //获取请求头
        String token = request.getHeader("user_token");
        log.info("获取路径: {}", request.getRequestURI());
        //令牌解析
        Claims claims = JWTUtil.parseJWT(token);
        if (claims == null) {
            log.error("令牌解析失败!");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        //把身份放进上下文，业务层用 LoginContext.getUserId() / isAdmin()
        Long userId = claims.get("userId") instanceof Number number ? number.longValue() : null;
        Object identityClaim = claims.get("identity");
        UserIdentityEnum identity = UserIdentityEnum.fromName(
                identityClaim == null ? null : String.valueOf(identityClaim));
        LoginContext.set(new LoginUser(userId, identity));

        //管理员接口校验
        if (handler instanceof HandlerMethod handlerMethod) {
            RequireAdmin requireAdmin = handlerMethod.getMethodAnnotation(RequireAdmin.class);
            if (requireAdmin == null) {
                requireAdmin = AnnotatedElementUtils.findMergedAnnotation(
                        handlerMethod.getBeanType(), RequireAdmin.class);
            }
            if (requireAdmin != null && !LoginContext.isAdmin()) {
                log.warn("非管理员访问管理接口，userId={}, identity={}, path={}",
                        userId, identity, request.getRequestURI());
                //注意：preHandle 返回 false 时 afterCompletion 不会执行，
                //这里必须自己清理 ThreadLocal，否则线程复用时上下文会残留
                LoginContext.clear();
                writeJson(response, requireAdmin.value());
                return false;
            }
        }
        return true;
    }

    /**
     * 请求结束必须清理，避免 Tomcat 线程复用时上下文串号
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        LoginContext.clear();
    }

    private void writeJson(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JacksonUtil.writeValueAsString(
                CommonResult.error(HttpServletResponse.SC_FORBIDDEN, message)));
    }
}
