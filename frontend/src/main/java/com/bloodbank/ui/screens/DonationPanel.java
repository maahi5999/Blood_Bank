package com.bloodbank.ui.screens;

import com.bloodbank.ui.api.ApiClient;
import com.bloodbank.ui.model.Donation;
import com.bloodbank.ui.model.Donor;
import com.bloodbank.ui.util.UIConstants;
import com.bloodbank.ui.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DonationPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    public DonationPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        initUI();
    }

    private void initUI() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        topPanel.add(UIHelper.createPageTitle("Donation Records"), BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnPanel.setOpaque(false);

        JButton registerBtn = UIHelper.createSuccessButton("+ Register Donation");
        registerBtn.addActionListener(e -> showRegisterDonationDialog());

        JButton refreshBtn = UIHelper.createInfoButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        btnPanel.add(registerBtn);
        btnPanel.add(refreshBtn);
        topPanel.add(btnPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Donor Name", "Blood Group", "Quantity (Units)", "Donation Date", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        SwingWorker<List<Donation>, Void> worker = new SwingWorker<List<Donation>, Void>() {
            @Override
            protected List<Donation> doInBackground() throws Exception {
                String json = ApiClient.get("/donations");
                return ApiClient.listFromJson(json, Donation.class);
            }
            @Override
            protected void done() {
                try {
                    List<Donation> donations = get();
                    tableModel.setRowCount(0);
                    for (Donation d : donations) {
                        tableModel.addRow(new Object[]{
                            d.id,
                            d.donor != null ? d.donor.name : "Unknown",
                            d.bloodGroup,
                            d.quantity,
                            d.donationDate != null ? d.donationDate.toString() : "",
                            d.notes != null ? d.notes : ""
                        });
                    }
                } catch (Exception e) {
                    UIHelper.showError(DonationPanel.this, "Failed to load donations: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void showRegisterDonationDialog() {
        SwingWorker<List<Donor>, Void> loader = new SwingWorker<List<Donor>, Void>() {
            @Override
            protected List<Donor> doInBackground() throws Exception {
                String json = ApiClient.get("/donors/eligible");
                return ApiClient.listFromJson(json, Donor.class);
            }
            @Override
            protected void done() {
                try {
                    List<Donor> eligibleDonors = get();
                    if (eligibleDonors.isEmpty()) {
                        UIHelper.showError(DonationPanel.this, "No eligible donors available at this time.");
                        return;
                    }
                    openDonationDialog(eligibleDonors);
                } catch (Exception e) {
                    UIHelper.showError(DonationPanel.this, "Failed to load donors: " + e.getMessage());
                }
            }
        };
        loader.execute();
    }

    private void openDonationDialog(List<Donor> eligibleDonors) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register Donation", true);
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JComboBox<Donor> donorBox = new JComboBox<>(eligibleDonors.toArray(new Donor[0]));
        donorBox.setFont(UIConstants.FONT_BODY);

        JTextField qtyField = new JTextField("1");
        JTextField notesField = new JTextField();

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        form.add(new JLabel("Eligible Donor *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(donorBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        form.add(new JLabel("Quantity (Units) *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(qtyField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        form.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        form.add(notesField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = UIHelper.createDangerButton("Cancel");
        JButton saveBtn = UIHelper.createSuccessButton("Register");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            Donor selectedDonor = (Donor) donorBox.getSelectedItem();
            if (selectedDonor == null) { UIHelper.showError(dialog, "Please select a donor"); return; }
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                if (qty <= 0) throw new NumberFormatException("Quantity must be positive");

                Map<String, Object> payload = new HashMap<>();
                payload.put("donorId", selectedDonor.id);
                payload.put("quantity", qty);
                payload.put("notes", notesField.getText().trim());

                SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        ApiClient.post("/donations", payload);
                        return null;
                    }
                    @Override
                    protected void done() {
                        try {
                            get();
                            dialog.dispose();
                            refresh();
                            UIHelper.showSuccess(DonationPanel.this, "Donation registered! Inventory updated.");
                        } catch (Exception ex) {
                            UIHelper.showError(dialog, "Failed: " + ex.getMessage());
                        }
                    }
                };
                worker.execute();
            } catch (NumberFormatException ex) {
                UIHelper.showError(dialog, "Please enter a valid quantity");
            }
        });

        btnPanel.add(cancelBtn); btnPanel.add(saveBtn);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
