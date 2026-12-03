package com.apex.banking.service;

import com.apex.banking.dto.*;
import com.apex.banking.entity.Employee;
import com.apex.banking.entity.Transaction;
import com.apex.banking.repository.EmployeeRepository;
import com.apex.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
public class BankingService {

    private final EmployeeRepository employeeRepository;
    private final TransactionRepository transactionRepository;
    private final Random random = new Random();

    public BankingService(EmployeeRepository employeeRepository, TransactionRepository transactionRepository) {
        this.employeeRepository = employeeRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with ID: " + id));
    }

    public Employee getEmployeeByAccountNumber(Integer accountNumber) {
        return employeeRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with Account Number: " + accountNumber));
    }

    public Employee resolveEmployee(Integer empId, Integer accountNumber) {
        if (empId != null) {
            return getEmployeeById(empId);
        } else if (accountNumber != null) {
            return getEmployeeByAccountNumber(accountNumber);
        } else {
            throw new IllegalArgumentException("Either Employee ID or Account Number must be provided");
        }
    }

    @Transactional
    public Employee createEmployee(EmployeeRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee name is required");
        }
        if (request.getSalary() != null && request.getSalary() < 0) {
            throw new IllegalArgumentException("Salary cannot be negative");
        }
        if (request.getBalance() != null && request.getBalance() < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        int accNo = request.getAccountNumber() != null && request.getAccountNumber() > 0
                ? request.getAccountNumber()
                : 100_000_000 + random.nextInt(900_000_000);

        Employee emp = new Employee();
        emp.setName(request.getName().trim());
        emp.setEmail(request.getEmail() != null ? request.getEmail().trim() : "");
        emp.setPassword(request.getPassword() != null ? request.getPassword() : "pass123");
        emp.setSalary(request.getSalary() != null ? request.getSalary() : 0);
        emp.setAge(request.getAge() != null ? request.getAge() : 25);
        emp.setBalance(request.getBalance() != null ? request.getBalance() : 0);
        emp.setAccountNumber(accNo);

        Employee saved = employeeRepository.save(emp);

        if (saved.getBalance() > 0) {
            transactionRepository.save(new Transaction(saved.getId(), "ACCOUNT_OPEN", saved.getBalance(),
                    "Account opened with initial deposit"));
        }
        return saved;
    }

    @Transactional
    public Employee updateEmployee(Integer id, EmployeeRequest request) {
        Employee emp = getEmployeeById(id);
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            emp.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            emp.setEmail(request.getEmail().trim());
        }
        if (request.getAge() != null) {
            emp.setAge(request.getAge());
        }
        if (request.getSalary() != null) {
            if (request.getSalary() < 0) throw new IllegalArgumentException("Salary cannot be negative");
            emp.setSalary(request.getSalary());
        }
        return employeeRepository.save(emp);
    }

    @Transactional
    public void deleteEmployee(Integer id) {
        Employee emp = getEmployeeById(id);
        employeeRepository.delete(emp);
    }

    public List<Employee> searchEmployees(String query, String type) {
        if (query == null || query.trim().isEmpty()) {
            return employeeRepository.findAll();
        }
        String cleanQuery = query.trim();
        if ("age".equalsIgnoreCase(type)) {
            try {
                int age = Integer.parseInt(cleanQuery);
                return employeeRepository.findByAge(age);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid age format");
            }
        } else if ("account".equalsIgnoreCase(type) || "accountNumber".equalsIgnoreCase(type)) {
            try {
                int acc = Integer.parseInt(cleanQuery);
                return employeeRepository.findByAccountNumber(acc)
                        .map(List::of)
                        .orElse(List.of());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid account number format");
            }
        } else {
            return employeeRepository.findByNameContainingIgnoreCase(cleanQuery);
        }
    }

    @Transactional
    public Employee deposit(DepositRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }
        Employee emp = resolveEmployee(request.getEmpId(), request.getAccountNumber());
        int newBalance = emp.getBalance() + request.getAmount();
        emp.setBalance(newBalance);
        Employee saved = employeeRepository.save(emp);

        transactionRepository.save(new Transaction(saved.getId(), "DEPOSIT", request.getAmount(),
                "Deposit via Apex Terminal into Account #" + saved.getAccountNumber()));
        return saved;
    }

    @Transactional
    public Employee withdraw(WithdrawRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }
        Employee emp = resolveEmployee(request.getEmpId(), request.getAccountNumber());
        if (emp.getBalance() < request.getAmount()) {
            throw new IllegalArgumentException("Overdraft Denied: Insufficient balance (" + emp.getBalance() + ") for requested withdrawal (" + request.getAmount() + ")");
        }

        int newBalance = emp.getBalance() - request.getAmount();
        emp.setBalance(newBalance);
        Employee saved = employeeRepository.save(emp);

        transactionRepository.save(new Transaction(saved.getId(), "WITHDRAW", request.getAmount(),
                "Cash withdrawal from Account #" + saved.getAccountNumber()));
        return saved;
    }

    @Transactional
    public TransferResult transfer(TransferRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }

        Employee sender = resolveEmployee(request.getFromEmpId(), request.getFromAccountNumber());
        Employee receiver = resolveEmployee(request.getToEmpId(), request.getToAccountNumber());

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Cannot transfer funds to the identical account");
        }

        if (sender.getBalance() < request.getAmount()) {
            throw new IllegalArgumentException("Transfer Failed: Sender has insufficient balance (" + sender.getBalance() + ") to transfer " + request.getAmount());
        }

        sender.setBalance(sender.getBalance() - request.getAmount());
        receiver.setBalance(receiver.getBalance() + request.getAmount());

        employeeRepository.save(sender);
        employeeRepository.save(receiver);

        transactionRepository.save(new Transaction(sender.getId(), "TRANSFER_OUT", request.getAmount(),
                "Transfer to Account #" + receiver.getAccountNumber() + " (" + receiver.getName() + ")"));
        transactionRepository.save(new Transaction(receiver.getId(), "TRANSFER_IN", request.getAmount(),
                "Transfer received from Account #" + sender.getAccountNumber() + " (" + sender.getName() + ")"));

        return new TransferResult(sender, receiver, request.getAmount());
    }

    @Transactional
    public Employee addBonus(BonusRequest request) {
        if (request.getBonusAmount() == null || request.getBonusAmount() <= 0) {
            throw new IllegalArgumentException("Bonus amount must be positive");
        }
        Employee emp = getEmployeeById(request.getEmpId());
        emp.setSalary(emp.getSalary() + request.getBonusAmount());
        Employee saved = employeeRepository.save(emp);

        transactionRepository.save(new Transaction(saved.getId(), "BONUS", request.getBonusAmount(),
                "Bonus disbursed to salary"));
        return saved;
    }

    @Transactional
    public Employee updateAccountNumber(Integer id) {
        Employee emp = getEmployeeById(id);
        int newAccNo = 100_000_000 + random.nextInt(900_000_000);
        emp.setAccountNumber(newAccNo);
        return employeeRepository.save(emp);
    }

    public List<Transaction> getRecentTransactions() {
        return transactionRepository.findTop50ByOrderByDateDesc();
    }

    public record TransferResult(Employee sender, Employee receiver, Integer amount) {}
}
