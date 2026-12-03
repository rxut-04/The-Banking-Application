package com.apex.banking.controller;

import com.apex.banking.dto.*;
import com.apex.banking.entity.Employee;
import com.apex.banking.service.BankingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operations")
public class OperationController {

    private final BankingService bankingService;

    public OperationController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<Employee>> deposit(@RequestBody DepositRequest request) {
        try {
            Employee updated = bankingService.deposit(request);
            return ResponseEntity.ok(ApiResponse.ok("Amount deposited successfully. New balance: $" + updated.getBalance(), updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<Employee>> withdraw(@RequestBody WithdrawRequest request) {
        try {
            Employee updated = bankingService.withdraw(request);
            return ResponseEntity.ok(ApiResponse.ok("Amount withdrawn successfully. New balance: $" + updated.getBalance(), updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<BankingService.TransferResult>> transfer(@RequestBody TransferRequest request) {
        try {
            BankingService.TransferResult result = bankingService.transfer(request);
            String msg = String.format("Interbank Transfer Executed: $%d transferred from #%d (%s) to #%d (%s).",
                    result.amount(),
                    result.sender().getAccountNumber(), result.sender().getName(),
                    result.receiver().getAccountNumber(), result.receiver().getName());
            return ResponseEntity.ok(ApiResponse.ok(msg, result));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/bonus")
    public ResponseEntity<ApiResponse<Employee>> addBonus(@RequestBody BonusRequest request) {
        try {
            Employee updated = bankingService.addBonus(request);
            return ResponseEntity.ok(ApiResponse.ok("Bonus disbursed. Updated salary: $" + updated.getSalary(), updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
