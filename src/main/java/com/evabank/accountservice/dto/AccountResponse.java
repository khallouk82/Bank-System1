package com.evabank.accountservice.dto;

import com.evabank.accountservice.enums.AccountStatus;
import com.evabank.accountservice.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountResponse {

    private Long accountId; // Stores the generated account id
    private String accountNumber; // Stores the generated unique account number
    private AccountType accountType; // Stores the account type
    private BigDecimal balance; // Stores the current balance
    private AccountStatus status; // Stores the account status
    private LocalDateTime createdAt; // Stores creation timestamp

    public Long getAccountId() { // Returns accountId
        return accountId; // Returns the field value
    }

    public void setAccountId(Long accountId) { // Sets accountId
        this.accountId = accountId; // Assigns the incoming value
    }

    public String getAccountNumber() { // Returns accountNumber
        return accountNumber; // Returns the field value
    }

    public void setAccountNumber(String accountNumber) { // Sets accountNumber
        this.accountNumber = accountNumber; // Assigns the incoming value
    }

    public AccountType getAccountType() { // Returns accountType
        return accountType; // Returns the field value
    }

    public void setAccountType(AccountType accountType) { // Sets accountType
        this.accountType = accountType; // Assigns the incoming value
    }

    public BigDecimal getBalance() { // Returns balance
        return balance; // Returns the field value
    }

    public void setBalance(BigDecimal balance) { // Sets balance
        this.balance = balance; // Assigns the incoming value
    }

    public AccountStatus getStatus() { // Returns status
        return status; // Returns the field value
    }

    public void setStatus(AccountStatus status) { // Sets status
        this.status = status; // Assigns the incoming value
    }

    public LocalDateTime getCreatedAt() { // Returns createdAt
        return createdAt; // Returns the field value
    }

    public void setCreatedAt(LocalDateTime createdAt) { // Sets createdAt
        this.createdAt = createdAt; // Assigns the incoming value
    }
}
