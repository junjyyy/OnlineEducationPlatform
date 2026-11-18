package com.onlineedu.common;

/**
 * 当前登录用户上下文
 * <p>
 * 拦截器验完 token 后，把用户 id 和角色存进来；
 * Controller / Service 里随时可以取，不用再手动传参数。
 * <p>
 * 为什么用 ThreadLocal？因为每个请求由一条独立线程处理，
 * ThreadLocal 的数据只在"本线程"内可见，请求之间不会串。
 * ⚠️ 一定要在请求结束时 clear()，否则线程池复用线程会导致数据残留！
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setRole(String role) {
        ROLE.set(role);
    }

    /** 角色：STUDENT / TEACHER / ADMIN */
    public static String getRole() {
        return ROLE.get();
    }

    /** 请求结束时必须调用，清理线程数据 */
    public static void clear() {
        USER_ID.remove();
        ROLE.remove();
    }
}