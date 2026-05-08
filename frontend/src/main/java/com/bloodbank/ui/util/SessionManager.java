package com.bloodbank.ui.util;

public class SessionManager {
    private static String token;
    private static String username;
    private static String role;
    private static String fullName;

    public static void setSession(String token, String username, String role, String fullName) {
        SessionManager.token = token;
        SessionManager.username = username;
        SessionManager.role = role;
        SessionManager.fullName = fullName;
    }

    public static void clearSession() {
        token = null;
        username = null;
        role = null;
        fullName = null;
    }

    public static String getToken() { return token; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }
    public static String getFullName() { return fullName; }
    public static boolean isAdmin() { return "ADMIN".equals(role); }
    public static boolean isLoggedIn() { return token != null; }
}
