package com.trung.thread.exercise.payment.concurrency;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class AccountLockManager {
    private final ConcurrentHashMap<Long, ReentrantLock> locks = new ConcurrentHashMap<>();

    public ReentrantLock getLock(Long accountId) {
        return locks.computeIfAbsent(accountId, id -> new ReentrantLock());
    }
}
