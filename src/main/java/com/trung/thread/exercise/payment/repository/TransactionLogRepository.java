package com.trung.thread.exercise.payment.repository;

import com.trung.thread.exercise.payment.entity.TransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionLogRepository extends JpaRepository<TransactionLog, Long> {
}
