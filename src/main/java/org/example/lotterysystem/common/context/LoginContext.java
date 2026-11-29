package org.example.lotterysystem.common.context;

/**
 * 当前请求的登录用户上下文
 * <p>
 * 由 LoginInterceptor 在 preHandle 里写入、afterCompletion 里清理，
 * 业务层用它拿当前登录人，避免每个方法都从 Claims 里解析一遍。
 * <p>
 * 注意：ThreadLocal 必须成对 set/clear，否则 Tomcat 线程复用时会把上个请求的用户串给下一个请求。
 */
public final class LoginContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private LoginContext() {
    }

    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 当前登录用户 id，未登录返回 null
     */
    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUserId();
    }

    /**
     * 当前登录人是否管理员，未登录返回 false
     */
    public static boolean isAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && user.isAdmin();
    }
}
