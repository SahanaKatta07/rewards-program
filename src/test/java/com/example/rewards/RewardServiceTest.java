package com.example.rewards;

import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.Customer;
import com.example.rewards.model.RewardSummary;
import com.example.rewards.model.Transaction;
import com.example.rewards.repository.TransactionRepository;
import com.example.rewards.service.RewardService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest
class RewardServiceTest {

    @MockBean
    private TransactionRepository repo;

    @Autowired
    private RewardService rewardService;

    // ✅ Test 1: Customer with no transactions
    @Test
    void testNoTransactions() {
        Customer customer = new Customer(1L, "Alice", "9876543210");
        when(repo.findCustomer(1L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        RewardSummary summary = rewardService.getRewardsForCustomer(1L, 3, LocalDate.now());

        assertEquals(0, summary.getTotalPoints());
        assertTrue(summary.getMonthlyPoints().isEmpty());
    }

    // ✅ Test 2: Transactions under $50 (no rewards)
    @Test
    void testTransactionsUnder50() {
        Customer customer = new Customer(2L, "Bob", "9876501234");
        when(repo.findCustomer(2L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(2L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(
                        new Transaction(2L, 30, LocalDate.of(2025, 1, 10)),
                        new Transaction(2L, 45, LocalDate.of(2025, 2, 15))
                ));

        RewardSummary summary = rewardService.getRewardsForCustomer(2L, 3, LocalDate.of(2025, 3, 31));

        assertEquals(0, summary.getTotalPoints());
    }

    // ✅ Test 3: Transaction between $50 and $100
    @Test
    void testTransactionBetween50And100() {
        Customer customer = new Customer(3L, "Charlie", "9123456789");
        when(repo.findCustomer(3L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(3L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(
                        new Transaction(3L, 80, LocalDate.of(2025, 1, 20)) // should earn 30 points
                ));

        RewardSummary summary = rewardService.getRewardsForCustomer(3L, 3, LocalDate.of(2025, 3, 31));

        assertEquals(30, summary.getTotalPoints());
    }

    // ✅ Test 4: Transaction over $100
    @Test
    void testTransactionOver100() {
        Customer customer = new Customer(4L, "David", "9988776655");
        when(repo.findCustomer(4L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(4L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(
                        new Transaction(4L, 120, LocalDate.of(2025, 1, 25)) // should earn 90 points
                ));

        RewardSummary summary = rewardService.getRewardsForCustomer(4L, 3, LocalDate.of(2025, 3, 31));

        assertEquals(90, summary.getTotalPoints());
    }

    // ✅ Test 5: Multiple transactions across months
    @Test
    void testMultipleTransactionsAcrossMonths() {
        Customer customer = new Customer(5L, "Eve", "9876001122");
        when(repo.findCustomer(5L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(5L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(
                        new Transaction(5L, 120, LocalDate.of(2025, 1, 10)), // 90 pts
                        new Transaction(5L, 75, LocalDate.of(2025, 2, 12)),  // 25 pts
                        new Transaction(5L, 200, LocalDate.of(2025, 3, 5))   // 250 pts
                ));

        RewardSummary summary = rewardService.getRewardsForCustomer(5L, 3, LocalDate.of(2025, 3, 31));

        assertEquals(365, summary.getTotalPoints());
        assertEquals(3, summary.getMonthlyPoints().size());
    }

    // ✅ Test 6: Customer not found
    @Test
    void testCustomerNotFound() {
        when(repo.findCustomer(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> rewardService.getRewardsForCustomer(99L, 3, LocalDate.now()));
    }
}
