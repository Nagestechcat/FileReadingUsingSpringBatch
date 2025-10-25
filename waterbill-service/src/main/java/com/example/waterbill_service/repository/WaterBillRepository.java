package com.example.waterbill_service.repository;

import com.example.waterbill_service.model.WaterBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WaterBillRepository extends JpaRepository<WaterBill,Long> {
    Optional<WaterBill> findByCustomerIdIgnoreCase(String customerId);
}
