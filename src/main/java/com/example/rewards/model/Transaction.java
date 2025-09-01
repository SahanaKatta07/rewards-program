package com.example.rewards.model;

import java.time.LocalDate;

public class Transaction {
    private Long customerId;
    private double amount;
    private LocalDate date;

    public Transaction() {}

    public Transaction(Long customerId, double amount, LocalDate date) {
        this.customerId = customerId;
        this.amount = amount;
        this.date = date;
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
