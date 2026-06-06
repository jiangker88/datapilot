package com.datapilot.backend.common.context;

public class UserContext {
    private static final ThreadLocal<Long> USER_CONTEXT = new ThreadLocal<>();

    public static void setCurrentUser(Long userId) {
        USER_CONTEXT.set(userId);
    }

    public static Long getCurrentUser() {
        return USER_CONTEXT.get();
    }

    public static void remove() {
        USER_CONTEXT.remove();
    }
}