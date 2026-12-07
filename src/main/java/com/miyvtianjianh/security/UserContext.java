package com.miyvtianjianh.security;

public class UserContext {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<TerminalType> TERMINAL = new ThreadLocal<>();
    private static final ThreadLocal<Long> SHOP_ID = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> IS_ADMIN = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static void setTerminal(TerminalType terminal) {
        TERMINAL.set(terminal);
    }

    public static TerminalType getTerminal() {
        return TERMINAL.get();
    }

    public static void setShopId(Long shopId) {
        SHOP_ID.set(shopId);
    }

    public static Long getShopId() {
        return SHOP_ID.get();
    }

    public static void setAdmin(boolean isAdmin) {
        IS_ADMIN.set(isAdmin);
    }

    public static boolean isAdmin() {
        return Boolean.TRUE.equals(IS_ADMIN.get());
    }

    public static void clear() {
        USER_ID.remove();
        TERMINAL.remove();
        SHOP_ID.remove();
        IS_ADMIN.remove();
    }
}