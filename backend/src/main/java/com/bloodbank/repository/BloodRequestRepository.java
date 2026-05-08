package com.bloodbank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.bloodbank.entity.BloodRequest;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    List<BloodRequest> findByStatus(String status);
    List<BloodRequest> findByBloodGroup(String bloodGroup);

    @Query("SELECT COUNT(r) FROM BloodRequest r WHERE r.status = 'PENDING'")
    long countPendingRequests();

    @Query("SELECT r FROM BloodRequest r ORDER BY r.requestDate DESC")
    List<BloodRequest> findAllOrderByDateDesc();
}
