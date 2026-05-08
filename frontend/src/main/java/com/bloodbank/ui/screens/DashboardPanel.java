package com.bloodbank.ui.screens;

import com.bloodbank.ui.api.ApiClient;
import com.bloodbank.ui.model.DashboardStats;
import com.bloodbank.ui.util.UIConstants;
import com.bloodbank.ui.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private JLabel totalDonorsLabel, totalUnitsLabel, pendingLabel, donationsLabel;
    private JPanel alertsPanel;
    private JPanel stockPanel;
    private BloodStockChart stockChart;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        header.add(UIHelper.createPageTitle("Dashboard"), BorderLayout.WEST);

        JButton refreshBtn = UIHelper.createInfoButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(refreshBtn);
        header.add(btnPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Stat cards
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setOpaque(false);

        totalDonorsLabel = new JLabel("0");
        totalUnitsLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        donationsLabel = new JLabel("0");

        statsRow.add(createStatCard("Total Donors", totalDonorsLabel, UIConstants.INFO));
        statsRow.add(createStatCard("Available Units", totalUnitsLabel, UIConstants.ACCENT));
        statsRow.add(createStatCard("Pending Requests", pendingLabel, UIConstants.WARNING));
        statsRow.add(createStatCard("Total Donations", donationsLabel, UIConstants.PRIMARY));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1; gbc.weighty = 0.15;
        content.add(statsRow, gbc);

        // Blood stock grid
        stockPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        stockPanel.setOpaque(false);
        JPanel stockCard = UIHelper.createCard("Blood Stock by Group");
        stockCard.add(stockPanel, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5; gbc.weighty = 0.35;
        content.add(stockCard, gbc);

        // Alerts panel
        alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setBackground(Color.WHITE);
        JScrollPane alertsScroll = new JScrollPane(alertsPanel);
        alertsScroll.setBorder(BorderFactory.createEmptyBorder());
        JPanel alertsCard = UIHelper.createCard("Alerts & Notifications");
        alertsCard.add(alertsScroll, BorderLayout.CENTER);

        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.5; gbc.weighty = 0.35;
        content.add(alertsCard, gbc);

        // Simple bar chart (no external library)
        stockChart = new BloodStockChart();
        JPanel chartCard = UIHelper.createCard("Blood Stock Chart");
        chartCard.add(stockChart, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1; gbc.weighty = 0.5;
        content.add(chartCard, gbc);

        add(new JScrollPane(content), BorderLayout.CENTER);
        refresh();
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.FONT_BODY);
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(titleLabel);
        return card;
    }

    public void refresh() {
        SwingWorker<DashboardStats, Void> worker = new SwingWorker<DashboardStats, Void>() {
            @Override
            protected DashboardStats doInBackground() throws Exception {
                String json = ApiClient.get("/dashboard");
                return ApiClient.fromJson(json, DashboardStats.class);
            }
            @Override
            protected void done() {
                try {
                    DashboardStats stats = get();
                    updateUI(stats);
                } catch (Exception e) {
                    // server may not be running yet
                }
            }
        };
        worker.execute();
    }

    private void updateUI(DashboardStats stats) {
        totalDonorsLabel.setText(String.valueOf(stats.totalDonors));
        totalUnitsLabel.setText(String.valueOf(stats.totalAvailableUnits));
        pendingLabel.setText(String.valueOf(stats.pendingRequests));
        donationsLabel.setText(String.valueOf(stats.totalDonations));

        stockPanel.removeAll();
        if (stats.stockByBloodGroup != null) {
            for (Map.Entry<String, Integer> entry : stats.stockByBloodGroup.entrySet()) {
                int qty = entry.getValue();
                Color cardColor = qty == 0 ? UIConstants.DANGER : qty <= 5 ? UIConstants.WARNING : UIConstants.ACCENT;
                JPanel bloodCard = new JPanel();
                bloodCard.setLayout(new BoxLayout(bloodCard, BoxLayout.Y_AXIS));
                bloodCard.setBackground(cardColor);
                bloodCard.setBorder(new EmptyBorder(8, 8, 8, 8));

                JLabel bgLabel = new JLabel(entry.getKey());
                bgLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                bgLabel.setForeground(Color.WHITE);
                bgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                JLabel qtyLabel = new JLabel(qty + " units");
                qtyLabel.setFont(UIConstants.FONT_SMALL);
                qtyLabel.setForeground(new Color(255, 255, 255, 200));
                qtyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

                bloodCard.add(bgLabel);
                bloodCard.add(qtyLabel);
                stockPanel.add(bloodCard);
            }
            stockChart.setData(stats.stockByBloodGroup);
        }

        alertsPanel.removeAll();
        boolean hasAlerts = false;
        if (stats.lowStockAlerts != null) {
            for (String alert : stats.lowStockAlerts) {
                alertsPanel.add(createAlertLabel("⚠ " + alert, UIConstants.WARNING));
                hasAlerts = true;
            }
        }
        if (stats.expiryAlerts != null) {
            for (String alert : stats.expiryAlerts) {
                alertsPanel.add(createAlertLabel("⏰ " + alert, UIConstants.DANGER));
                hasAlerts = true;
            }
        }
        if (!hasAlerts) {
            JLabel noAlerts = new JLabel("✓ No alerts at this time");
            noAlerts.setFont(UIConstants.FONT_BODY);
            noAlerts.setForeground(UIConstants.ACCENT);
            noAlerts.setBorder(new EmptyBorder(10, 5, 5, 5));
            alertsPanel.add(noAlerts);
        }

        stockPanel.revalidate(); stockPanel.repaint();
        alertsPanel.revalidate(); alertsPanel.repaint();
    }

    private JLabel createAlertLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.FONT_BODY);
        label.setForeground(color);
        label.setBorder(new EmptyBorder(5, 5, 5, 5));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Simple bar chart drawn with Java2D — no external library needed */
    static class BloodStockChart extends JPanel {
        private Map<String, Integer> data;

        BloodStockChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(0, 180));
        }

        void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data == null || data.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            int padding = 40, barGap = 8;
            int n = data.size();
            int barWidth = (w - padding * 2 - barGap * (n - 1)) / n;
            int maxVal = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            if (maxVal == 0) maxVal = 1;

            int chartH = h - padding - 30;
            int i = 0;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int x = padding + i * (barWidth + barGap);
                int barH = (int) ((double) entry.getValue() / maxVal * chartH);
                int y = h - padding - barH;

                int qty = entry.getValue();
                Color barColor = qty == 0 ? UIConstants.DANGER : qty <= 5 ? UIConstants.WARNING : UIConstants.ACCENT;
                g2.setColor(barColor);
                g2.fillRoundRect(x, y, barWidth, barH, 4, 4);

                // Label
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                String label = entry.getKey();
                g2.drawString(label, x + (barWidth - fm.stringWidth(label)) / 2, h - padding + 14);

                // Value on top
                String val = String.valueOf(entry.getValue());
                g2.setColor(barColor.darker());
                g2.drawString(val, x + (barWidth - fm.stringWidth(val)) / 2, y - 3);
                i++;
            }

            // Baseline
            g2.setColor(new Color(0xDDDDDD));
            g2.drawLine(padding, h - padding, w - padding, h - padding);
        }
    }
}
