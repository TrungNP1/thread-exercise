package com.trung.thread.exercise.payment.controller;

import com.trung.thread.exercise.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/run")
    public Map<String, Object> run(@RequestParam(defaultValue = "1000") int transactions,
                                   @RequestParam(defaultValue = "20") int threads) throws InterruptedException {
        paymentService.runRandomTransfers(transactions, threads);
        return Map.of(
                "message", "done",
                "transactions", transactions,
                "threads", threads,
                "totalMoney", paymentService.totalMoney(),
                "accountCount", paymentService.accountCount()
        );
    }

    @GetMapping("/total-money")
    public Map<String, Long> totalMoney() {
        return Map.of("totalMoney", paymentService.totalMoney());
    }
}