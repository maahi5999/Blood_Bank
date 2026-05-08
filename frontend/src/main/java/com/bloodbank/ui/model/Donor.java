package com.bloodbank.ui.model;

import java.time.LocalDate;

public class Donor {
    public Long id;
    public String name;
    public int age;
    public String gender;
    public String bloodGroup;
    public String contact;
    public String address;
    public LocalDate lastDonationDate;
    public boolean active;

    public boolean isEligible() {
        if (lastDonationDate == null) return true;
        return lastDonationDate.plusDays(90).isBefore(LocalDate.now())
                || lastDonationDate.plusDays(90).isEqual(LocalDate.now());
    }

    @Override
    public String toString() {
        return name + " (" + bloodGroup + ")";
    }
}
