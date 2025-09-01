package com.example.rewards;

import com.example.rewards.model.Customer;
import com.example.rewards.model.Transaction;
import com.example.rewards.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class RewardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionRepository repo;

    //Test: Fetch rewards for a customer
    @Test
    void testGetRewardsForCustomer() throws Exception {
        Customer customer = new Customer(1L, "Sahana", "9876543210");
        when(repo.findCustomer(1L)).thenReturn(Optional.of(customer));
        when(repo.findTransactions(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Arrays.asList(
                        new Transaction(1L, 120, LocalDate.of(2025, 1, 10)), // 90 pts
                        new Transaction(1L, 75, LocalDate.of(2025, 2, 15))   // 25 pts
                ));

        mockMvc.perform(get("/api/rewards/1?months=3&end=2025-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Sahana"))
                .andExpect(jsonPath("$.totalPoints").value(115));
    }

    // Test: Customer not found
    @Test
    void testCustomerNotFound() throws Exception {
        when(repo.findCustomer(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/rewards/99?months=3&end=2025-03-31"))
                .andExpect(status().isNotFound());
    }

    // Test: Get all customers
    @Test
    void testGetAllCustomers() throws Exception {
        when(repo.getCustomers()).thenReturn(Arrays.asList(
                new Customer(1L, "Sahana", "9876543210"),
                new Customer(2L, "Joshi", "9123456789")
        ));

        mockMvc.perform(get("/api/rewards/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Sahana"))
                .andExpect(jsonPath("$[0].phone").value("9876543210"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Joshi"))
                .andExpect(jsonPath("$[1].phone").value("9123456789"));
    }

    // Test: Search customer by phone
    @Test
    void testSearchCustomerByPhone() throws Exception {
        Customer customer = new Customer(3L, "Yashwanth", "9988776655");
        when(repo.findByPhone(anyString())).thenReturn(Optional.of(customer));

        mockMvc.perform(get("/api/rewards/customers/search?phone=9988776655"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Yashwanth"))
                .andExpect(jsonPath("$.phone").value("9988776655"));
    }

    // Test: Search by phone - not found
    @Test
    void testSearchCustomerByPhoneNotFound() throws Exception {
        when(repo.findByPhone("1111111111")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customers/search?phone=1111111111"))
                .andExpect(status().isNotFound());
    }
}
