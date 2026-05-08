package com.bloodbank.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bloodbank.entity.Donation;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorId(Long donorId);

    @Query("SELECT d FROM Donation d WHERE d.donationDate BETWEEN :start AND :end ORDER BY d.donationDate DESC")
    List<Donation> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT SUM(d.quantity) FROM Donation d WHERE d.donationDate BETWEEN :start AND :end")
    Integer getTotalDonatedUnits(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
