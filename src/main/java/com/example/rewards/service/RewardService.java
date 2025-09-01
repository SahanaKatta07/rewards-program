package com.example.rewards.service;

import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.*;
import com.example.rewards.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private final TransactionRepository repo;

    public RewardService(TransactionRepository repo) {
        this.repo = repo;
    }

    private int calculatePoints(double amount) {
        int points = 0;
        if (amount > 100) {
            points += (int)((amount - 100) * 2);
            points += 50;
        } else if (amount > 50) {
            points += (int)(amount - 50);
        }
        return points;
    }

    private String monthKey(LocalDate date) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM-yyyy", Locale.ENGLISH);
        return date.format(fmt).toUpperCase(Locale.ENGLISH);
    }

    public RewardSummary getRewardsForCustomer(Long customerId, int months, LocalDate endDate) {
        LocalDate end = (endDate == null) ? LocalDate.now() : endDate;
        LocalDate start = end.minusMonths(months).withDayOfMonth(1);

        Customer customer = repo.findCustomer(customerId)
                .orElseThrow(() -> new NotFoundException("Customer " + customerId + " not found"));

        List<Transaction> txns = repo.findTransactions(customerId, start, end);

        List<TransactionDetail> details = txns.stream()
                .map(t -> new TransactionDetail(t.getAmount(), t.getDate(), calculatePoints(t.getAmount())))
                .collect(Collectors.toList());

        Map<String, Integer> monthly = new LinkedHashMap<>();
        details.forEach(d -> monthly.merge(monthKey(d.getDate()), d.getPoints(), Integer::sum));

        int total = details.stream().mapToInt(TransactionDetail::getPoints).sum();

        return new RewardSummary(customer.getId(), customer.getName(), monthly, total, details);
    }

    public CompletableFuture<RewardSummary> getRewardsForCustomerAsync(Long customerId, int months, LocalDate endDate) {
        LocalDate end = (endDate == null) ? LocalDate.now() : endDate;
        LocalDate start = end.minusMonths(months).withDayOfMonth(1);

        return repo.findTransactionsAsync(customerId, start, end).thenApply(txns -> {
            Customer customer = repo.findCustomer(customerId)
                    .orElseThrow(() -> new NotFoundException("Customer " + customerId + " not found"));

            List<TransactionDetail> details = txns.stream()
                    .map(t -> new TransactionDetail(t.getAmount(), t.getDate(), calculatePoints(t.getAmount())))
                    .collect(Collectors.toList());

            Map<String, Integer> monthly = new LinkedHashMap<>();
            details.forEach(d -> monthly.merge(monthKey(d.getDate()), d.getPoints(), Integer::sum));
            int total = details.stream().mapToInt(TransactionDetail::getPoints).sum();

            return new RewardSummary(customer.getId(), customer.getName(), monthly, total, details);
        });
    }

    public List<RewardSummary> getRewardsForAllCustomers(int months, LocalDate endDate) {
        LocalDate end = (endDate == null) ? LocalDate.now() : endDate;
        LocalDate start = end.minusMonths(months).withDayOfMonth(1);

        Map<Long, List<Transaction>> byCustomer = repo.findTransactions(start, end).stream()
                .collect(Collectors.groupingBy(Transaction::getCustomerId));

        return repo.getCustomers().stream()
                .map(c -> {
                    List<Transaction> txns = byCustomer.getOrDefault(c.getId(), Collections.emptyList());
                    List<TransactionDetail> details = txns.stream()
                            .map(t -> new TransactionDetail(t.getAmount(), t.getDate(), calculatePoints(t.getAmount())))
                            .collect(Collectors.toList());
                    Map<String, Integer> monthly = new LinkedHashMap<>();
                    details.forEach(d -> monthly.merge(monthKey(d.getDate()), d.getPoints(), Integer::sum));
                    int total = details.stream().mapToInt(TransactionDetail::getPoints).sum();
                    return new RewardSummary(c.getId(), c.getName(), monthly, total, details);
                })
                .collect(Collectors.toList());
    }

    public Customer findByPhone(String phone) {
        return repo.findByPhone(phone)
                .orElseThrow(() -> new NotFoundException("Customer not found with phone: " + phone));
    }
	 public List<Customer> getAllCustomers() {
	     return repo.getCustomers();
	 }
}
