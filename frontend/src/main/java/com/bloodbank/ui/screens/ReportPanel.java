package com.bloodbank.ui.screens;

import com.bloodbank.ui.api.ApiClient;
import com.bloodbank.ui.model.BloodInventory;
import com.bloodbank.ui.model.BloodRequest;
import com.bloodbank.ui.model.Donation;
import com.bloodbank.ui.model.Donor;
import com.bloodbank.ui.util.UIConstants;
import com.bloodbank.ui.util.UIHelper;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.List;

public class ReportPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> reportTypeBox;
    private String currentReportType;

    public ReportPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        initUI();
    }

    private void initUI() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UIHelper.createPageTitle("Reports"), BorderLayout.WEST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbar.setOpaque(false);

        reportTypeBox = new JComboBox<>(new String[]{"Donor Report", "Inventory Report", "Donation Report", "Request History"});
        reportTypeBox.setFont(UIConstants.FONT_BODY);
        reportTypeBox.setPreferredSize(new Dimension(200, 36));

        JButton generateBtn = UIHelper.createPrimaryButton("Generate");
        generateBtn.addActionListener(e -> generateReport());

        JButton exportCsvBtn = UIHelper.createSuccessButton("Export CSV");
        exportCsvBtn.addActionListener(e -> exportCSV());

        toolbar.add(new JLabel("Report Type:"));
        toolbar.add(reportTypeBox);
        toolbar.add(generateBtn);
        toolbar.add(exportCsvBtn);

        topPanel.add(headerRow, BorderLayout.NORTH);
        topPanel.add(toolbar, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);
    }

    private void generateReport() {
        currentReportType = (String) reportTypeBox.getSelectedItem();
        if ("Donor Report".equals(currentReportType)) loadDonorReport();
        else if ("Inventory Report".equals(currentReportType)) loadInventoryReport();
        else if ("Donation Report".equals(currentReportType)) loadDonationReport();
        else loadRequestReport();
    }

    private void loadDonorReport() {
        SwingWorker<List<Donor>, Void> worker = new SwingWorker<List<Donor>, Void>() {
            @Override protected List<Donor> doInBackground() throws Exception {
                return ApiClient.listFromJson(ApiClient.get("/donors"), Donor.class);
            }
            @Override protected void done() {
                try {
                    List<Donor> list = get();
                    tableModel.setColumnIdentifiers(new String[]{"ID", "Name", "Age", "Gender", "Blood Group", "Contact", "Last Donation", "Eligible"});
                    tableModel.setRowCount(0);
                    for (Donor d : list) {
                        tableModel.addRow(new Object[]{d.id, d.name, d.age, d.gender, d.bloodGroup, d.contact,
                                d.lastDonationDate != null ? d.lastDonationDate : "Never", d.isEligible() ? "Yes" : "No"});
                    }
                } catch (Exception e) { UIHelper.showError(ReportPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void loadInventoryReport() {
        SwingWorker<List<BloodInventory>, Void> worker = new SwingWorker<List<BloodInventory>, Void>() {
            @Override protected List<BloodInventory> doInBackground() throws Exception {
                return ApiClient.listFromJson(ApiClient.get("/inventory"), BloodInventory.class);
            }
            @Override protected void done() {
                try {
                    List<BloodInventory> list = get();
                    tableModel.setColumnIdentifiers(new String[]{"ID", "Blood Group", "Quantity", "Expiry Date", "Added Date", "Source", "Status"});
                    tableModel.setRowCount(0);
                    for (BloodInventory inv : list) {
                        String status = inv.isExpired() ? "Expired" : inv.isExpiringSoon() ? "Expiring Soon" : "OK";
                        tableModel.addRow(new Object[]{inv.id, inv.bloodGroup, inv.quantity, inv.expiryDate, inv.addedDate, inv.source, status});
                    }
                } catch (Exception e) { UIHelper.showError(ReportPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void loadDonationReport() {
        SwingWorker<List<Donation>, Void> worker = new SwingWorker<List<Donation>, Void>() {
            @Override protected List<Donation> doInBackground() throws Exception {
                return ApiClient.listFromJson(ApiClient.get("/donations"), Donation.class);
            }
            @Override protected void done() {
                try {
                    List<Donation> list = get();
                    tableModel.setColumnIdentifiers(new String[]{"ID", "Donor", "Blood Group", "Quantity", "Date", "Notes"});
                    tableModel.setRowCount(0);
                    for (Donation d : list) {
                        tableModel.addRow(new Object[]{d.id, d.donor != null ? d.donor.name : "", d.bloodGroup, d.quantity, d.donationDate, d.notes});
                    }
                } catch (Exception e) { UIHelper.showError(ReportPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void loadRequestReport() {
        SwingWorker<List<BloodRequest>, Void> worker = new SwingWorker<List<BloodRequest>, Void>() {
            @Override protected List<BloodRequest> doInBackground() throws Exception {
                return ApiClient.listFromJson(ApiClient.get("/requests"), BloodRequest.class);
            }
            @Override protected void done() {
                try {
                    List<BloodRequest> list = get();
                    tableModel.setColumnIdentifiers(new String[]{"ID", "Patient", "Hospital", "Blood Group", "Units", "Status", "Request Date", "Processed Date"});
                    tableModel.setRowCount(0);
                    for (BloodRequest r : list) {
                        tableModel.addRow(new Object[]{r.id, r.patientName, r.hospital, r.bloodGroup, r.units, r.status, r.requestDate, r.processedDate});
                    }
                } catch (Exception e) { UIHelper.showError(ReportPanel.this, e.getMessage()); }
            }
        };
        worker.execute();
    }

    private void exportCSV() {
        if (tableModel.getRowCount() == 0) { UIHelper.showError(this, "Generate a report first"); return; }
        JFileChooser fc = new JFileChooser();
        String defaultName = (currentReportType != null ? currentReportType.replace(" ", "_") : "report") + ".csv";
        fc.setSelectedFile(new File(defaultName));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            // Headers
            StringBuilder header = new StringBuilder();
            for (int i = 0; i < tableModel.getColumnCount(); i++) {
                if (i > 0) header.append(",");
                header.append(escapeCsv(tableModel.getColumnName(i)));
            }
            pw.println(header);

            // Rows
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                StringBuilder row = new StringBuilder();
                for (int c = 0; c < tableModel.getColumnCount(); c++) {
                    if (c > 0) row.append(",");
                    Object val = tableModel.getValueAt(r, c);
                    row.append(escapeCsv(val != null ? val.toString() : ""));
                }
                pw.println(row);
            }
            UIHelper.showSuccess(this, "CSV exported to: " + file.getAbsolutePath());
        } catch (Exception e) {
            UIHelper.showError(this, "Failed to export CSV: " + e.getMessage());
        }
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
