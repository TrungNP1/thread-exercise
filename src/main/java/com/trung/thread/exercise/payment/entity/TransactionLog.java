package com.trung.thread.exercise.payment.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class TransactionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String threadName;
    private Long fromAccountId;
    private Long toAccountId;
    private long amount;
    private String status;
    private LocalDateTime createdAt;

    public static TransactionLog success(String threadName, Long fromId, Long toId, long amount) {
        TransactionLog log = new TransactionLog();
        log.threadName = threadName;
        log.fromAccountId = fromId;
        log.toAccountId = toId;
        log.amount = amount;
        log.status = "SUCCESS";
        log.createdAt = LocalDateTime.now();
        return log;
    }

    public static TransactionLog failed(String threadName, Long fromId, Long toId, long amount) {
        TransactionLog log = new TransactionLog();
        log.threadName = threadName;
        log.fromAccountId = fromId;
        log.toAccountId = toId;
        log.amount = amount;
        log.status = "FAILED";
        log.createdAt = LocalDateTime.now();
        return log;
    }
}
