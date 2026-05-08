package com.bloodbank.ui.screens;

import com.bloodbank.ui.api.ApiClient;
import com.bloodbank.ui.model.Donor;
import com.bloodbank.ui.util.SessionManager;
import com.bloodbank.ui.util.UIConstants;
import com.bloodbank.ui.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DonorPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private List<Donor> donors = new ArrayList<>();
    private JTextField searchField;
    private JComboBox<String> bloodGroupFilter;

    public DonorPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        initUI();
    }

    private void initUI() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerRow.add(UIHelper.createPageTitle("Donor Management"), BorderLayout.WEST);

        JButton addBtn = UIHelper.createSuccessButton("+ Add Donor");
        addBtn.addActionListener(e -> showDonorDialog(null));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(addBtn);
        headerRow.add(btnPanel, BorderLayout.EAST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbar.setOpaque(false);

        searchField = UIHelper.createSearchField("Search by name or contact...");
        searchField.addActionListener(e -> performSearch());

        JButton searchBtn = UIHelper.createInfoButton("Search");
        searchBtn.addActionListener(e -> performSearch());

        String[] bgOptions = {"All Blood Groups", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        bloodGroupFilter = new JComboBox<>(bgOptions);
        bloodGroupFilter.setFont(UIConstants.FONT_BODY);
        bloodGroupFilter.addActionListener(e -> filterByBloodGroup());

        JButton eligibleBtn = UIHelper.createWarningButton("Eligible Only");
        eligibleBtn.addActionListener(e -> showEligibleOnly());

        JButton refreshBtn = UIHelper.createInfoButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(new JLabel("  Blood Group:"));
        toolbar.add(bloodGroupFilter);
        toolbar.add(eligibleBtn);
        toolbar.add(refreshBtn);

        topPanel.add(headerRow, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Age", "Gender", "Blood Group", "Contact", "Last Donation", "Eligible", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return col == 8; }
        };

        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(8).setMinWidth(200);
        table.getColumnModel().getColumn(8).setCellRenderer(new ActionButtonRenderer());
        table.getColumnModel().getColumn(8).setCellEditor(new ActionButtonEditor(table, this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<List<Donor>, Void>() {
            @Override
            protected List<Donor> doInBackground() throws Exception {
                String json = ApiClient.get("/donors");
                return ApiClient.listFromJson(json, Donor.class);
            }
            @Override
            protected void done() {
                try {
                    donors = get();
                    populateTable(donors);
                } catch (Exception e) {
                    UIHelper.showError(DonorPanel.this, "Failed to load donors: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty() || query.equals("Search by name or contact...")) { refresh(); return; }
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<List<Donor>, Void>() {
            @Override
            protected List<Donor> doInBackground() throws Exception {
                String json = ApiClient.get("/donors/search?query=" + java.net.URLEncoder.encode(query, "UTF-8"));
                return ApiClient.listFromJson(json, Donor.class);
            }
            @Override
            protected void done() {
                try { populateTable(get()); } catch (Exception e) { UIHelper.showError(DonorPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void filterByBloodGroup() {
        String selected = (String) bloodGroupFilter.getSelectedItem();
        if ("All Blood Groups".equals(selected)) { refresh(); return; }
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<List<Donor>, Void>() {
            @Override
            protected List<Donor> doInBackground() throws Exception {
                String json = ApiClient.get("/donors/blood-group/" + java.net.URLEncoder.encode(selected, "UTF-8"));
                return ApiClient.listFromJson(json, Donor.class);
            }
            @Override
            protected void done() {
                try { populateTable(get()); } catch (Exception e) { UIHelper.showError(DonorPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void showEligibleOnly() {
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<List<Donor>, Void>() {
            @Override
            protected List<Donor> doInBackground() throws Exception {
                String json = ApiClient.get("/donors/eligible");
                return ApiClient.listFromJson(json, Donor.class);
            }
            @Override
            protected void done() {
                try { populateTable(get()); } catch (Exception e) { UIHelper.showError(DonorPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Donor> donorList) {
        tableModel.setRowCount(0);
        for (Donor d : donorList) {
            tableModel.addRow(new Object[]{
                d.id, d.name, d.age, d.gender, d.bloodGroup, d.contact,
                d.lastDonationDate != null ? d.lastDonationDate.toString() : "Never",
                d.isEligible() ? "Yes" : "No",
                "actions"
            });
        }
    }

    public void showDonorDialog(Donor donor) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                donor == null ? "Add Donor" : "Edit Donor", true);
        dialog.setSize(500, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = new JTextField(donor != null ? donor.name : "");
        JTextField ageField = new JTextField(donor != null ? String.valueOf(donor.age) : "");
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        if (donor != null && donor.gender != null) genderBox.setSelectedItem(donor.gender);
        JComboBox<String> bgBox = new JComboBox<>(UIConstants.BLOOD_GROUPS);
        if (donor != null) bgBox.setSelectedItem(donor.bloodGroup);
        JTextField contactField = new JTextField(donor != null ? donor.contact : "");
        JTextField addressField = new JTextField(donor != null ? donor.address : "");
        JTextField lastDonationField = new JTextField(
                donor != null && donor.lastDonationDate != null ? donor.lastDonationDate.toString() : "");
        lastDonationField.setToolTipText("Format: YYYY-MM-DD");

        addFormRow(form, gbc, 0, "Name *", nameField);
        addFormRow(form, gbc, 1, "Age *", ageField);
        addFormRow(form, gbc, 2, "Gender", genderBox);
        addFormRow(form, gbc, 3, "Blood Group *", bgBox);
        addFormRow(form, gbc, 4, "Contact", contactField);
        addFormRow(form, gbc, 5, "Address", addressField);
        addFormRow(form, gbc, 6, "Last Donation (YYYY-MM-DD)", lastDonationField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = UIHelper.createDangerButton("Cancel");
        JButton saveBtn = UIHelper.createSuccessButton("Save");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            if (nameField.getText().trim().isEmpty()) {
                UIHelper.showError(dialog, "Name is required");
                return;
            }
            try {
                Donor d = donor != null ? donor : new Donor();
                d.name = nameField.getText().trim();
                d.age = Integer.parseInt(ageField.getText().trim());
                d.gender = (String) genderBox.getSelectedItem();
                d.bloodGroup = (String) bgBox.getSelectedItem();
                d.contact = contactField.getText().trim();
                d.address = addressField.getText().trim();
                String ld = lastDonationField.getText().trim();
                d.lastDonationDate = ld.isEmpty() ? null : LocalDate.parse(ld);

                SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        if (donor == null) ApiClient.post("/donors", d);
                        else ApiClient.put("/donors/" + donor.id, d);
                        return null;
                    }
                    @Override
                    protected void done() {
                        try {
                            get();
                            dialog.dispose();
                            refresh();
                            UIHelper.showSuccess(DonorPanel.this, "Donor saved successfully");
                        } catch (Exception ex) {
                            UIHelper.showError(dialog, "Failed to save: " + ex.getMessage());
                        }
                    }
                };
                worker.execute();
            } catch (Exception ex) {
                UIHelper.showError(dialog, "Invalid input: " + ex.getMessage());
            }
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void deleteDonor(int row) {
        if (!SessionManager.isAdmin()) {
            UIHelper.showError(this, "Only admins can delete donors");
            return;
        }
        Long id = (Long) tableModel.getValueAt(row, 0);
        if (UIHelper.showConfirm(this, "Delete this donor?")) {
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    ApiClient.delete("/donors/delete/" + id);
                    return null;
                }
                @Override
                protected void done() {
                    try { get(); refresh(); } catch (Exception e) { UIHelper.showError(DonorPanel.this, e.getMessage()); }
                }
            };
            worker.execute();
        }
    }

    public Donor getDonorAtRow(int row) {
        if (donors == null || row < 0 || row >= tableModel.getRowCount()) return null;
        Long id = (Long) tableModel.getValueAt(row, 0);
        return donors.stream().filter(d -> d.id != null && d.id.equals(id)).findFirst().orElse(null);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        panel.add(new JLabel(label + ":"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    static class ActionButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionButtonRenderer() { setLayout(new FlowLayout(FlowLayout.CENTER, 3, 3)); setOpaque(true); }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            removeAll();
            setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            JButton edit = new JButton("Edit"); edit.setFont(UIConstants.FONT_SMALL); edit.setBackground(UIConstants.INFO); edit.setForeground(Color.WHITE); edit.setBorderPainted(false);
            JButton del = new JButton("Delete"); del.setFont(UIConstants.FONT_SMALL); del.setBackground(UIConstants.DANGER); del.setForeground(Color.WHITE); del.setBorderPainted(false);
            add(edit); add(del);
            return this;
        }
    }

    static class ActionButtonEditor extends DefaultCellEditor {
        private final JTable table;
        private final DonorPanel panel;
        private int currentRow;

        ActionButtonEditor(JTable table, DonorPanel panel) {
            super(new JCheckBox());
            this.table = table;
            this.panel = panel;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            currentRow = row;
            JPanel cellPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 3));
            cellPanel.setBackground(t.getSelectionBackground());
            JButton edit = new JButton("Edit"); edit.setFont(UIConstants.FONT_SMALL); edit.setBackground(UIConstants.INFO); edit.setForeground(Color.WHITE); edit.setBorderPainted(false);
            edit.addActionListener(e -> { fireEditingStopped(); Donor d = panel.getDonorAtRow(currentRow); if (d != null) panel.showDonorDialog(d); });
            JButton del = new JButton("Delete"); del.setFont(UIConstants.FONT_SMALL); del.setBackground(UIConstants.DANGER); del.setForeground(Color.WHITE); del.setBorderPainted(false);
            del.addActionListener(e -> { fireEditingStopped(); panel.deleteDonor(currentRow); });
            cellPanel.add(edit); cellPanel.add(del);
            return cellPanel;
        }

        @Override
        public Object getCellEditorValue() { return ""; }
    }
}
