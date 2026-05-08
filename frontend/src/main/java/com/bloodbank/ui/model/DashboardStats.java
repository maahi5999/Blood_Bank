package com.bloodbank.ui.model;

import java.util.List;
import java.util.Map;

public class DashboardStats {
    public long totalDonors;
    public long totalAvailableUnits;
    public long pendingRequests;
    public long totalDonations;
    public Map<String, Integer> stockByBloodGroup;
    public List<String> lowStockAlerts;
    public List<String> expiryAlerts;
}
