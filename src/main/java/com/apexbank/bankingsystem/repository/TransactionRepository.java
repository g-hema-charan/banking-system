package com.apexbank.bankingsystem.repository;

import com.apexbank.bankingsystem.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {
    List<TransactionRecord> findByAccountNumberOrderByTimestampDesc(String accountNumber);
    List<TransactionRecord> findAllByOrderByTimestampDesc();
}
