package com.apex.banking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Transaction_id")
    private Integer id;

    @Column(name = "Emp_id", nullable = false)
    private Integer empId;

    @Column(name = "Type", nullable = false, length = 20)
    private String type;

    @Column(name = "Amount", nullable = false)
    private Integer amount;

    @Column(name = "Date", insertable = false, updatable = false)
    private LocalDateTime date;

    @Column(name = "Description", length = 255)
    private String description;

    public Transaction() {}

    public Transaction(Integer empId, String type, Integer amount, String description) {
        this.empId = empId;
        this.type = type;
        this.amount = amount;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
