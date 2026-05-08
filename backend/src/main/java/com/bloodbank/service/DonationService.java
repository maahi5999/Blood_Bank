package com.bloodbank.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bloodbank.entity.Donation;
import com.bloodbank.entity.Donor;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.DonorRepository;

@Service
public class DonationService {

    @Autowired private DonationRepository donationRepository;
    @Autowired private DonorService donorService;
    @Autowired private DonorRepository donorRepository;
    @Autowired private InventoryService inventoryService;

    public List<Donation> getAllDonations() {
        return donationRepository.findAll();
    }

    public List<Donation> getDonationsByDonor(Long donorId) {
        return donationRepository.findByDonorId(donorId);
    }

    public Donation registerDonation(Long donorId, int quantity, String notes) {
        Donor donor = donorService.getDonorById(donorId);

        if (!donorService.isDonorEligible(donor)) {
            throw new RuntimeException("Donor is not eligible to donate yet. Must wait 90 days since last donation.");
        }

        // Create donation record
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setDonationDate(LocalDate.now());
        donation.setQuantity(quantity);
        donation.setNotes(notes);
        donation.setBloodGroup(donor.getBloodGroup());

        // Update donor's last donation date directly
        donor.setLastDonationDate(LocalDate.now());
        donorRepository.save(donor);

        // Add to inventory (default expiry: 42 days for whole blood)
        inventoryService.addStock(donor.getBloodGroup(), quantity, LocalDate.now().plusDays(42));

        return donationRepository.save(donation);
    }

    public List<Donation> getDonationsByDateRange(LocalDate start, LocalDate end) {
        return donationRepository.findByDateRange(start, end);
    }

    public long getTotalDonations() {
        return donationRepository.count();
    }
}
