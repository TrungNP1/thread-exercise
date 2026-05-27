package com.trung.thread.exercise.payment.repository;

import com.trung.thread.exercise.payment.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
