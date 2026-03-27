package com.banking.banking_api.controller;

import com.banking.banking_api.dto.TransferRequest;
import com.banking.banking_api.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BankingController {

    private final PaymentService paymentService;

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "app", "Banking API"));
    }

    @GetMapping("/accounts/{id}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getBalance(id));
    }

    @PostMapping("/payments/transfer")
    public ResponseEntity<Map<String, Object>> transfer(
            @Valid @RequestBody TransferRequest req) {
        return ResponseEntity.ok(paymentService.transfer(req));
    }
}