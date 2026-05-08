package com.bloodbank.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bloodbank.dto.DashboardStats;

@Service
public class DashboardService {

    @Autowired private DonorService donorService;
    @Autowired private InventoryService inventoryService;
    @Autowired private BloodRequestService requestService;
    @Autowired private DonationService donationService;

    public DashboardStats getStats() {
        DashboardStats stats = new DashboardStats();

        stats.setTotalDonors(donorService.getAllDonors().size());
        stats.setTotalDonations(donationService.getTotalDonations());
        stats.setPendingRequests(requestService.getPendingCount());

        Map<String, Integer> stockMap = inventoryService.getStockByBloodGroup();
        stats.setStockByBloodGroup(stockMap);
        stats.setTotalAvailableUnits(stockMap.values().stream().mapToLong(Integer::longValue).sum());

        stats.setLowStockAlerts(inventoryService.getLowStockAlerts());
        stats.setExpiryAlerts(inventoryService.getExpiryAlerts());

        return stats;
    }
}
