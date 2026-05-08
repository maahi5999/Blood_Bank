package com.bloodbank.dto;

import java.util.List;
import java.util.Map;

public class DashboardStats {
    private long totalDonors;
    private long totalAvailableUnits;
    private long pendingRequests;
    private long totalDonations;
    private Map<String, Integer> stockByBloodGroup;
    private List<String> lowStockAlerts;
    private List<String> expiryAlerts;

    public long getTotalDonors() { return totalDonors; }
    public void setTotalDonors(long totalDonors) { this.totalDonors = totalDonors; }
    public long getTotalAvailableUnits() { return totalAvailableUnits; }
    public void setTotalAvailableUnits(long totalAvailableUnits) { this.totalAvailableUnits = totalAvailableUnits; }
    public long getPendingRequests() { return pendingRequests; }
    public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }
    public long getTotalDonations() { return totalDonations; }
    public void setTotalDonations(long totalDonations) { this.totalDonations = totalDonations; }
    public Map<String, Integer> getStockByBloodGroup() { return stockByBloodGroup; }
    public void setStockByBloodGroup(Map<String, Integer> stockByBloodGroup) { this.stockByBloodGroup = stockByBloodGroup; }
    public List<String> getLowStockAlerts() { return lowStockAlerts; }
    public void setLowStockAlerts(List<String> lowStockAlerts) { this.lowStockAlerts = lowStockAlerts; }
    public List<String> getExpiryAlerts() { return expiryAlerts; }
    public void setExpiryAlerts(List<String> expiryAlerts) { this.expiryAlerts = expiryAlerts; }
}
