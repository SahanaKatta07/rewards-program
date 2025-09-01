package com.example.rewards.repository;

import com.example.rewards.model.Customer;
import com.example.rewards.model.Transaction;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

@Repository
public class TransactionRepository {

    private final List<Customer> customers = new ArrayList<>();
    private final List<Transaction> transactions = new ArrayList<>();
    
    @PostConstruct
    public void init() {
    	try {
            loadCustomers();
        } catch (IOException e) {
            System.err.println("Failed to load customers.csv: " + e.getMessage());
        }
        try {
            loadTransactions();
        } catch (IOException e) {
            System.err.println("Failed to load transactions.csv: " + e.getMessage());
        }
    }

    private void loadCustomers() throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/customers.csv")))) {

            customers.addAll(reader.lines()
                .skip(1)
                .map(line -> line.split(","))
                .map(arr -> new Customer(
                    Long.parseLong(arr[0]),
                    arr[1],
                    arr[2]   // phone
                ))
                .collect(Collectors.toList()));
        } catch (NullPointerException e) {
            throw new IOException("customers.csv not found on classpath", e);
        } catch (IOException e) {
            throw e; // bubble up IO errors
        } catch (Exception e) {
            throw new IOException("Failed to parse customers.csv", e);
        }
    }


    private void loadTransactions() throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getClass().getResourceAsStream("/transactions.csv")))) {

            transactions.addAll(reader.lines()
                .skip(1)
                .map(line -> line.split(","))
                .map(arr -> new Transaction(
                    Long.parseLong(arr[0]),
                    Double.parseDouble(arr[1]),
                    LocalDate.parse(arr[2])
                ))
                .collect(Collectors.toList()));
        } catch (NullPointerException e) {
            throw new IOException("transactions.csv not found on classpath", e);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Failed to parse transactions.csv", e);
        }
    }

    public List<Customer> getCustomers() {
        return customers;
    }

    public Optional<Customer> findCustomer(Long id) {
        return customers.stream().filter(c -> Objects.equals(c.getId(), id)).findFirst();
    }

    public List<Transaction> findTransactions(Long customerId, LocalDate start, LocalDate end) {
        return transactions.stream()
                .filter(t -> Objects.equals(t.getCustomerId(), customerId))
                .filter(t -> !t.getDate().isBefore(start) && !t.getDate().isAfter(end))
                .collect(Collectors.toList());
    }

    public List<Transaction> findTransactions(LocalDate start, LocalDate end) {
        return transactions.stream()
                .filter(t -> !t.getDate().isBefore(start) && !t.getDate().isAfter(end))
                .collect(Collectors.toList());
    }
    public Optional<Customer> findByPhone(String phone) {
        return customers.stream()
            .filter(c -> c.getPhone().equals(phone))
            .findFirst();
    }


    @Async
    public CompletableFuture<List<Transaction>> findTransactionsAsync(Long customerId, LocalDate start, LocalDate end) {
        // Simulate latency
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        return CompletableFuture.completedFuture(findTransactions(customerId, start, end));
    }
}
