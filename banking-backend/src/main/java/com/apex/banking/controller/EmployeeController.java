package com.apex.banking.controller;

import com.apex.banking.dto.ApiResponse;
import com.apex.banking.dto.EmployeeRequest;
import com.apex.banking.entity.Employee;
import com.apex.banking.service.BankingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final BankingService bankingService;

    public EmployeeController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Employee>>> getAllEmployees() {
        return ResponseEntity.ok(ApiResponse.ok("Employees retrieved successfully", bankingService.getAllEmployees()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Employee found", bankingService.getEmployeeById(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeByAccountNumber(@PathVariable Integer accountNumber) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Account found", bankingService.getEmployeeByAccountNumber(accountNumber)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Employee>>> searchEmployees(
            @RequestParam(required = false, defaultValue = "") String query,
            @RequestParam(required = false, defaultValue = "name") String type) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Search results", bankingService.searchEmployees(query, type)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Employee>> createEmployee(@RequestBody EmployeeRequest request) {
        try {
            Employee created = bankingService.createEmployee(request);
            return ResponseEntity.ok(ApiResponse.ok("Employee registered successfully", created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> updateEmployee(@PathVariable Integer id, @RequestBody EmployeeRequest request) {
        try {
            Employee updated = bankingService.updateEmployee(id, request);
            return ResponseEntity.ok(ApiResponse.ok("Employee updated successfully", updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Integer id) {
        try {
            bankingService.deleteEmployee(id);
            return ResponseEntity.ok(ApiResponse.ok("Employee deleted successfully", null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/account-number")
    public ResponseEntity<ApiResponse<Employee>> updateAccountNumber(@PathVariable Integer id) {
        try {
            Employee updated = bankingService.updateAccountNumber(id);
            return ResponseEntity.ok(ApiResponse.ok("Account number regenerated successfully", updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
