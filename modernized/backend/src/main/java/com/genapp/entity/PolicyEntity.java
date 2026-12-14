package com.genapp.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "policy")
public class PolicyEntity {
    @Id
    @Column(name = "policynumber")
    private Integer policyNumber;

    @Column(name = "customernumber", nullable = false)
    private Integer customerNumber;

    @Column(name = "issuedate")
    private LocalDate issueDate;

    @Column(name = "expirydate")
    private LocalDate expiryDate;

    @Column(name = "policytype", length = 1, nullable = false)
    private String policyType;

    @Column(name = "lastchanged", length = 26, nullable = false)
    private String lastChanged;

    @Column(name = "brokerid")
    private Integer brokerId;

    @Column(name = "brokersreference", length = 10)
    private String brokersReference;

    @Column(name = "payment")
    private Integer payment;

    @Column(name = "commission")
    private Short commission;

    public Integer getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(Integer policyNumber) { this.policyNumber = policyNumber; }
    public Integer getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(Integer customerNumber) { this.customerNumber = customerNumber; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getPolicyType() { return policyType; }
    public void setPolicyType(String policyType) { this.policyType = policyType; }
    public String getLastChanged() { return lastChanged; }
    public void setLastChanged(String lastChanged) { this.lastChanged = lastChanged; }
    public Integer getBrokerId() { return brokerId; }
    public void setBrokerId(Integer brokerId) { this.brokerId = brokerId; }
    public String getBrokersReference() { return brokersReference; }
    public void setBrokersReference(String brokersReference) { this.brokersReference = brokersReference; }
    public Integer getPayment() { return payment; }
    public void setPayment(Integer payment) { this.payment = payment; }
    public Short getCommission() { return commission; }
    public void setCommission(Short commission) { this.commission = commission; }
}
