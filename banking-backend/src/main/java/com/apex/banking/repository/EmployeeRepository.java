package com.apex.banking.repository;

import com.apex.banking.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByAccountNumber(Integer accountNumber);
    List<Employee> findByNameContainingIgnoreCase(String name);
    List<Employee> findByAge(Integer age);
}
