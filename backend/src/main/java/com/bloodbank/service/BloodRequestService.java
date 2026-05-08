package com.bloodbank.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.Donor;
import com.bloodbank.repository.BloodRequestRepository;

@Service
public class BloodRequestService {

    @Autowired private BloodRequestRepository requestRepository;
    @Autowired private InventoryService inventoryService;
    @Autowired private DonorService donorService;

    public List<BloodRequest> getAllRequests() {
        return requestRepository.findAllOrderByDateDesc();
    }

    public BloodRequest getById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }

    public BloodRequest createRequest(BloodRequest request) {
        request.setStatus("PENDING");
        request.setRequestDate(LocalDate.now());
        return requestRepository.save(request);
    }

    public BloodRequest approveRequest(Long id) {
        BloodRequest request = getById(id);
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Request is not in PENDING status");
        }

        boolean reduced = inventoryService.reduceStock(request.getBloodGroup(), request.getUnits());
        if (!reduced) {
            throw new RuntimeException("Insufficient blood stock for " + request.getBloodGroup()
                    + ". Required: " + request.getUnits() + " units");
        }

        request.setStatus("APPROVED");
        request.setProcessedDate(LocalDate.now());
        return requestRepository.save(request);
    }

    public BloodRequest rejectRequest(Long id, String reason) {
        BloodRequest request = getById(id);
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Request is not in PENDING status");
        }
        request.setStatus("REJECTED");
        request.setProcessedDate(LocalDate.now());
        request.setNotes(reason);
        return requestRepository.save(request);
    }

    public List<BloodRequest> getPendingRequests() {
        return requestRepository.findByStatus("PENDING");
    }

    public long getPendingCount() {
        return requestRepository.countPendingRequests();
    }

    public List<Donor> findMatchingDonors(String bloodGroup) {
        return donorService.getEligibleDonorsByBloodGroup(bloodGroup);
    }
}
