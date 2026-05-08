package com.bloodbank.ui.model;

import java.time.LocalDate;

public class BloodInventory {
    public Long id;
    public String bloodGroup;
    public int quantity;
    public LocalDate expiryDate;
    public LocalDate addedDate;
    public String source;

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isExpiringSoon() {
        return expiryDate != null && !isExpired()
                && expiryDate.isBefore(LocalDate.now().plusDays(7));
    }
}
