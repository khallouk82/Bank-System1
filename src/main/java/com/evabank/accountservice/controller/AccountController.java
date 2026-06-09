package com.evabank.accountservice.controller;

import com.evabank.accountservice.dto.AccountResponse;
import com.evabank.accountservice.dto.CreatAccountRequest;
import com.evabank.accountservice.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController // Marks this class as REST controller
@RequestMapping("/api/accounts") // Base path for account endpoints
public class AccountController { // Account controller

    private final AccountService accountService; // Service dependency

    public AccountController(AccountService accountService) { // Constructor injection
        this.accountService = accountService; // Assigns service
    }

    @PostMapping // Maps POST /api/accounts
    @PreAuthorize("hasRole('ADMIN')") // Restricts access to ADMIN only
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreatAccountRequest request) { // Handles account creation
        AccountResponse response = accountService.createAccount(request); // Calls service
        return ResponseEntity.status(HttpStatus.CREATED).body(response); // Returns 201 response
    }
    @GetMapping("/customer/{customerId}") // Maps GET /api/accounts/customer/{customerId}
    public ResponseEntity<List<AccountResponse>> getAccountsByCustomer(@PathVariable Long customerId) { // Handles fetching accounts by customer id
        List<AccountResponse> accounts = accountService.getAccountsByCustomerId(customerId); // Calls service to get customer accounts
        return ResponseEntity.ok(accounts); // Returns 200 OK with list of accounts
    } // Ends getAccountsByCustomer method

    @GetMapping("/customer/{customerId}/summary") // Maps GET /api/accounts/customer/{customerId}/summary
    public ResponseEntity<Map<String, BigDecimal>> getAccountSummary(@PathVariable Long customerId) { // Handles fetching account summary
        BigDecimal totalBalance = accountService.getAccountSummary(customerId); // Calls service to calculate total balance
        return ResponseEntity.ok(Map.of("totalBalance", totalBalance)); // Returns 200 OK with summary payload
    } // Ends getAccountSummary method
}

