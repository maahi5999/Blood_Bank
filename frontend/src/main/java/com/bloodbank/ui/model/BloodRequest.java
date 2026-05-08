package com.bloodbank.ui.model;

import java.time.LocalDate;

public class BloodRequest {
    public Long id;
    public String patientName;
    public String hospital;
    public String bloodGroup;
    public int units;
    public String status;
    public LocalDate requestDate;
    public LocalDate processedDate;
    public String notes;
    public String contactNumber;
}
