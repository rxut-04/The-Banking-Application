package com.apex.banking.repository;

import com.apex.banking.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    List<Transaction> findTop50ByOrderByDateDesc();
    List<Transaction> findByEmpIdOrderByDateDesc(Integer empId);
}
