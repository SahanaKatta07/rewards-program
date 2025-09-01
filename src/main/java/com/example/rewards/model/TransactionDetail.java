package com.example.rewards.model;

import java.time.LocalDate;

public class TransactionDetail {
    private double amount;
    private LocalDate date;
    private int points;

    public TransactionDetail() {}

    public TransactionDetail(double amount, LocalDate date, int points) {
        this.amount = amount;
        this.date = date;
        this.points = points;
    }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}
