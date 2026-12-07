package com.miyvtianjianh.security;

public enum TerminalType {
    APP, PC, ADMIN;

    public static TerminalType from(String s) {
        if (s == null) return null;
        try {
            return TerminalType.valueOf(s.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}