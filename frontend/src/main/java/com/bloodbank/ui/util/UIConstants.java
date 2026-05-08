package com.bloodbank.ui.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class UIConstants {
    // Colors
    public static final Color PRIMARY = new Color(0xC0392B);       // Blood red
    public static final Color PRIMARY_DARK = new Color(0x96281B);
    public static final Color PRIMARY_LIGHT = new Color(0xE74C3C);
    public static final Color ACCENT = new Color(0x2ECC71);        // Green for success
    public static final Color SUCCESS = new Color(0x27AE60);       // Green for success
    public static final Color WARNING = new Color(0xF39C12);       // Orange for warnings
    public static final Color DANGER = new Color(0xE74C3C);
    public static final Color INFO = new Color(0x3498DB);
    public static final Color SIDEBAR_BG = new Color(0x2C3E50);
    public static final Color SIDEBAR_TEXT = new Color(0xECF0F1);
    public static final Color SIDEBAR_HOVER = new Color(0x34495E);
    public static final Color SIDEBAR_ACTIVE = new Color(0xC0392B);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BG_LIGHT = new Color(0xF5F6FA);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // Sizes
    public static final int SIDEBAR_WIDTH = 220;
    public static final Dimension WINDOW_SIZE = new Dimension(1280, 800);

    // Blood groups
    public static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
}
