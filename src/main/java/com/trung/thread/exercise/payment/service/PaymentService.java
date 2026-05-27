package com.trung.thread.exercise.payment.service;

import com.trung.thread.exercise.payment.concurrency.AccountLockManager;
import com.trung.thread.exercise.payment.entity.Account;
import com.trung.thread.exercise.payment.entity.TransactionLog;
import com.trung.thread.exercise.payment.repository.AccountRepository;
import com.trung.thread.exercise.payment.repository.TransactionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private static final int INITIAL_ACCOUNT_COUNT = 100;
    private static final long INITIAL_BALANCE = 10_000L;

    private final AccountRepository accountRepository;
    private final TransactionLogRepository transactionLogRepository;
    private final AccountLockManager lockManager;

    @Transactional
    public void initAccountsIfEmpty() {
        // Seed dữ liệu ban đầu đúng theo đề: 100 account, mỗi account 10_000
        if (accountRepository.count() > 0) return;

        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < INITIAL_ACCOUNT_COUNT; i++) {
            Account account = new Account();
            account.setBalance(INITIAL_BALANCE);
            accounts.add(account);
        }
        accountRepository.saveAll(accounts);
    }

    public void runRandomTransfers(int txCount, int threadPoolSize) throws InterruptedException {
        initAccountsIfEmpty();

        // Pool cố định để mô phỏng nhiều giao dịch chạy đồng thời
        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        // Dùng latch để chờ toàn bộ tx hoàn thành trước khi tổng kết
        CountDownLatch latch = new CountDownLatch(txCount);

        List<Account> all = accountRepository.findAll();
        int n = all.size();
        Random random = new Random();

        for (int i = 0; i < txCount; i++) {
            executor.submit(() -> {
                try {
                    int fromIdx = random.nextInt(n);
                    int toIdx;
                    do {
                        toIdx = random.nextInt(n);
                    } while (toIdx == fromIdx);

                    Long fromId = all.get(fromIdx).getId();
                    Long toId = all.get(toIdx).getId();
                    long amount = random.nextInt(500) + 1L;

                    // Mỗi task là một giao dịch chuyển tiền độc lập
                    boolean ok = transfer(fromId, toId, amount);
                    if (ok) {
                        transactionLogRepository.save(TransactionLog.success(Thread.currentThread().getName(), fromId, toId, amount));
                        log.info("[{}] Transfer SUCCESS | FROM Account-{} | TO Account-{} | AMOUNT: {}",
                                Thread.currentThread().getName(), fromId, toId, amount);
                    } else {
                        transactionLogRepository.save(TransactionLog.failed(Thread.currentThread().getName(), fromId, toId, amount));
                        log.info("[{}] Transfer FAILED | FROM Account-{} | TO Account-{} | AMOUNT: {}",
                                Thread.currentThread().getName(), fromId, toId, amount);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        // Kiểm tra invariant quan trọng của bài: tổng tiền toàn hệ thống không đổi
        log.info("Total money after {} transactions: {}", txCount, totalMoney());
    }

    @Transactional
    public boolean transfer(Long fromId, Long toId, long amount) {
        if (fromId.equals(toId) || amount <= 0) return false;

        Long first = Math.min(fromId, toId);
        Long second = Math.max(fromId, toId);

        // Lock theo thứ tự id tăng dần để tránh deadlock khi 2 thread lock chéo
        var lock1 = lockManager.getLock(first);
        var lock2 = lockManager.getLock(second);

        lock1.lock();
        lock2.lock();
        try {
            Account from = accountRepository.findById(fromId).orElseThrow();
            Account to = accountRepository.findById(toId).orElseThrow();

            // Không cho rút quá số dư
            if (from.getBalance() < amount) {
                return false;
            }

            // Cập nhật theo cặp trừ/cộng để bảo toàn tổng tiền
            from.setBalance(from.getBalance() - amount);
            to.setBalance(to.getBalance() + amount);

            accountRepository.save(from);
            accountRepository.save(to);
            return true;
        } finally {
            lock2.unlock();
            lock1.unlock();
        }
    }

    @Transactional(readOnly = true)
    public long totalMoney() {
        return accountRepository.findAll()
                .stream()
                .mapToLong(Account::getBalance)
                .sum();
    }

    @Transactional(readOnly = true)
    public long accountCount() {
        return accountRepository.count();
    }
}
