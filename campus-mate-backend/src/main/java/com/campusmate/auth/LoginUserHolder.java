package com.campusmate.auth;

public final class LoginUserHolder {

    private static final ThreadLocal<LoginUserContext> HOLDER = new ThreadLocal<>();

    private LoginUserHolder() {
    }

    public static void set(LoginUserContext context) {
        HOLDER.set(context);
    }

    public static LoginUserContext get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUserContext context = HOLDER.get();
        if (context == null || context.getUserId() == null) {
            throw new IllegalArgumentException("请先登录");
        }
        return context.getUserId();
    }

    public static String getToken() {
        LoginUserContext context = HOLDER.get();
        return context == null ? null : context.getToken();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
