package com.bloodbank.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bloodbank.entity.BloodInventory;
import com.bloodbank.repository.BloodInventoryRepository;

@Service
public class InventoryService {

    private static final int LOW_STOCK_THRESHOLD = 5;
    private static final int EXPIRY_WARNING_DAYS = 7;

    @Autowired
    private BloodInventoryRepository inventoryRepository;

    public List<BloodInventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public BloodInventory getById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory record not found"));
    }

    public BloodInventory addInventory(BloodInventory inventory) {
        inventory.setAddedDate(LocalDate.now());
        return inventoryRepository.save(inventory);
    }

    public BloodInventory updateInventory(Long id, BloodInventory updated) {
        BloodInventory existing = getById(id);
        existing.setBloodGroup(updated.getBloodGroup());
        existing.setQuantity(updated.getQuantity());
        existing.setExpiryDate(updated.getExpiryDate());
        existing.setSource(updated.getSource());
        return inventoryRepository.save(existing);
    }

    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }

    public void removeExpiredBlood() {
        List<BloodInventory> expired = inventoryRepository.findExpiredBlood(LocalDate.now());
        inventoryRepository.deleteAll(expired);
    }

    public Map<String, Integer> getStockByBloodGroup() {
        List<Object[]> results = inventoryRepository.getAvailableStockByBloodGroup(LocalDate.now());
        Map<String, Integer> stock = new LinkedHashMap<>();
        for (String bg : new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"}) {
            stock.put(bg, 0);
        }
        for (Object[] row : results) {
            stock.put((String) row[0], ((Number) row[1]).intValue());
        }
        return stock;
    }

    public List<String> getLowStockAlerts() {
        Map<String, Integer> stock = getStockByBloodGroup();
        List<String> alerts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            if (entry.getValue() <= LOW_STOCK_THRESHOLD) {
                alerts.add(entry.getKey() + " blood is low: " + entry.getValue() + " units");
            }
        }
        return alerts;
    }

    public List<String> getExpiryAlerts() {
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(EXPIRY_WARNING_DAYS);
        List<BloodInventory> expiring = inventoryRepository.findExpiringBlood(today, warningDate);
        List<String> alerts = new ArrayList<>();
        for (BloodInventory inv : expiring) {
            alerts.add(inv.getBloodGroup() + " (" + inv.getQuantity() + " units) expires on " + inv.getExpiryDate());
        }
        return alerts;
    }

    public boolean reduceStock(String bloodGroup, int units) {
        Integer available = inventoryRepository.getTotalAvailableByBloodGroup(bloodGroup, LocalDate.now());
        if (available == null || available < units) return false;

        // Reduce from oldest batches first (FIFO)
        List<BloodInventory> batches = inventoryRepository.findByBloodGroup(bloodGroup);
        batches.sort(Comparator.comparing(BloodInventory::getExpiryDate));

        int remaining = units;
        for (BloodInventory batch : batches) {
            if (batch.getExpiryDate().isBefore(LocalDate.now())) continue;
            if (remaining <= 0) break;
            if (batch.getQuantity() <= remaining) {
                remaining -= batch.getQuantity();
                inventoryRepository.delete(batch);
            } else {
                batch.setQuantity(batch.getQuantity() - remaining);
                inventoryRepository.save(batch);
                remaining = 0;
            }
        }
        return true;
    }

    public void addStock(String bloodGroup, int units, LocalDate expiryDate) {
        BloodInventory inv = new BloodInventory();
        inv.setBloodGroup(bloodGroup);
        inv.setQuantity(units);
        inv.setExpiryDate(expiryDate);
        inv.setAddedDate(LocalDate.now());
        inv.setSource("donation");
        inventoryRepository.save(inv);
    }
}
