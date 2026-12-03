package com.apex.banking.dto;

public class BonusRequest {
    private Integer empId;
    private Integer bonusAmount;

    public BonusRequest() {}

    public Integer getEmpId() {
        return empId;
    }

    public void setEmpId(Integer empId) {
        this.empId = empId;
    }

    public Integer getBonusAmount() {
        return bonusAmount;
    }

    public void setBonusAmount(Integer bonusAmount) {
        this.bonusAmount = bonusAmount;
    }
}
