package com.example.rewards.controller;

import com.example.rewards.exception.NotFoundException;
import com.example.rewards.model.Customer;
import com.example.rewards.model.RewardSummary;
import com.example.rewards.service.RewardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/rewards")
@Validated
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/{customerId}")
    public RewardSummary getRewards(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "3") @Min(1) @Max(24) int months,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return rewardService.getRewardsForCustomer(customerId, months, end);
    }

    @GetMapping("/{customerId}/async")
    public CompletableFuture<RewardSummary> getRewardsAsync(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "3") @Min(1) @Max(24) int months,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return rewardService.getRewardsForCustomerAsync(customerId, months, end);
    }

    @GetMapping("/summary")
    public List<RewardSummary> getAll(
            @RequestParam(defaultValue = "3") @Min(1) @Max(24) int months,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return rewardService.getRewardsForAllCustomers(months, end);
    }
    @GetMapping("/customers/search")
    public Customer searchByPhone(@RequestParam String phone) {
        return rewardService.findByPhone(phone);
    }
    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return rewardService.getAllCustomers();
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
