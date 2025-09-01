package com.example.rewards.model;

import java.util.List;
import java.util.Map;

public class RewardSummary {
    private Long customerId;
    private String customerName;
    private Map<String, Integer> monthlyPoints; // e.g., "AUG-2025" -> 250
    private int totalPoints;
    private List<TransactionDetail> transactions;

    public RewardSummary() {}

    public RewardSummary(Long customerId, String customerName, Map<String, Integer> monthlyPoints, int totalPoints, List<TransactionDetail> transactions) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.monthlyPoints = monthlyPoints;
        this.totalPoints = totalPoints;
        this.transactions = transactions;
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Map<String, Integer> getMonthlyPoints() { return monthlyPoints; }
    public void setMonthlyPoints(Map<String, Integer> monthlyPoints) { this.monthlyPoints = monthlyPoints; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public List<TransactionDetail> getTransactions() { return transactions; }
    public void setTransactions(List<TransactionDetail> transactions) { this.transactions = transactions; }
}
