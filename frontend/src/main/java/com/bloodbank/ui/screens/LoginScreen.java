package com.bloodbank.ui.screens;

import com.bloodbank.ui.api.ApiClient;
import com.bloodbank.ui.util.SessionManager;
import com.bloodbank.ui.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class LoginScreen extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    public LoginScreen() {
        setTitle("Blood Bank Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // Left panel - branding
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(UIConstants.PRIMARY);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(60, 40, 60, 40));

        JLabel iconLabel = new JLabel("🩸");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Blood Bank");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("<html><center>Saving lives through<br>efficient blood management</center></html>");
        descLabel.setFont(UIConstants.FONT_BODY);
        descLabel.setForeground(new Color(255, 255, 255, 160));
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setBorder(new EmptyBorder(20, 0, 0, 0));

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(iconLabel);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(subtitleLabel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(descLabel);
        leftPanel.add(Box.createVerticalGlue());

        // Right panel - login form
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(60, 50, 60, 50));

        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        loginTitle.setForeground(UIConstants.SIDEBAR_BG);
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel loginSubtitle = new JLabel("Sign in to your account");
        loginSubtitle.setFont(UIConstants.FONT_BODY);
        loginSubtitle.setForeground(Color.GRAY);
        loginSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UIConstants.FONT_BOLD);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLabel.setBorder(new EmptyBorder(20, 0, 5, 0));

        usernameField = new JTextField();
        usernameField.setFont(UIConstants.FONT_BODY);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UIConstants.FONT_BOLD);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passLabel.setBorder(new EmptyBorder(15, 0, 5, 0));

        passwordField = new JPasswordField();
        passwordField.setFont(UIConstants.FONT_BODY);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(UIConstants.FONT_SMALL);
        statusLabel.setForeground(UIConstants.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        loginButton = new JButton("Sign In");
        loginButton.setBackground(UIConstants.PRIMARY);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        loginButton.addActionListener(e -> performLogin());
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) performLogin();
            }
        });

        rightPanel.add(loginTitle);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(loginSubtitle);
        rightPanel.add(userLabel);
        rightPanel.add(usernameField);
        rightPanel.add(passLabel);
        rightPanel.add(passwordField);
        rightPanel.add(statusLabel);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(loginButton);
        rightPanel.add(Box.createVerticalGlue());

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        setContentPane(mainPanel);
    }

    /** Extract a string field from a simple JSON object without external dependencies */
    private static String extractJsonField(String json, String field) {
        String key = "\"" + field + "\"";
        int idx = json.indexOf(key);
        if (idx < 0) return "";
        int colon = json.indexOf(':', idx + key.length());
        if (colon < 0) return "";
        int start = json.indexOf('"', colon + 1);
        if (start < 0) return "";
        int end = json.indexOf('"', start + 1);
        if (end < 0) return "";
        return json.substring(start + 1, end);
    }

    private void performLogin() {        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");
        statusLabel.setText(" ");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            String token, role, fullName, errorMsg;

            @Override
            protected Void doInBackground() {
                try {
                    Map<String, String> payload = new HashMap<>();
                    payload.put("username", username);
                    payload.put("password", password);
                    String response = ApiClient.post("/auth/login", payload);
                    // Simple JSON field extraction (avoids direct Gson import)
                    token = extractJsonField(response, "token");
                    role = extractJsonField(response, "role");
                    fullName = extractJsonField(response, "fullName");
                } catch (Exception e) {
                    errorMsg = "Invalid credentials or server not running.";
                }
                return null;
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                if (token != null) {
                    ApiClient.setToken(token);
                    SessionManager.setSession(token, username, role, fullName);
                    dispose();
                    SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
                } else {
                    statusLabel.setText(errorMsg != null ? errorMsg : "Connection failed.");
                }
            }
        };
        worker.execute();
    }
}
