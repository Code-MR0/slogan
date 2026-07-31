package com.ccb.slogan.config;

/**
 * 当前请求用户上下文（ThreadLocal），用于多租户隔离和操作日志记录。
 * 在 JwtAuthenticationFilter 中设置，请求结束后清除。
 */
public class UserContextHolder {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();
    private static final ThreadLocal<String> SYSTEM_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_ROLE = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setUsername(String username) {
        USERNAME.set(username);
    }

    public static String getUsername() {
        return USERNAME.get();
    }

    public static void setSystemId(String systemId) {
        SYSTEM_ID.set(systemId);
    }

    public static String getSystemId() {
        return SYSTEM_ID.get();
    }

    public static void setCurrentRole(String role) {
        CURRENT_ROLE.set(role);
    }

    public static String getCurrentRole() {
        return CURRENT_ROLE.get();
    }

    public static void clear() {
        USER_ID.remove();
        USERNAME.remove();
        SYSTEM_ID.remove();
        CURRENT_ROLE.remove();
    }
}
