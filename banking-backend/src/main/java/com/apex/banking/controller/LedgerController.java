package com.apex.banking.controller;

import com.apex.banking.dto.ApiResponse;
import com.apex.banking.entity.Transaction;
import com.apex.banking.service.BankingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LedgerController {

    private final BankingService bankingService;

    public LedgerController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.ok("System Operational", Map.of(
                "status", "UP",
                "service", "Apex Banking REST Core",
                "version", "1.0.0"
        )));
    }

    @GetMapping("/ledger")
    public ResponseEntity<ApiResponse<List<Transaction>>> getLedger() {
        return ResponseEntity.ok(ApiResponse.ok("Ledger transactions retrieved", bankingService.getRecentTransactions()));
    }
}
