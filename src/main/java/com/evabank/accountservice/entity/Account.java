package com.evabank.accountservice.entity;

import com.evabank.accountservice.enums.AccountStatus;
import com.evabank.accountservice.enums.AccountType;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Entity // Marks this class as a database entity
@Table(name = "accounts") // Maps entity to accounts table
public class Account { // Declares the Account entity


    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Uses auto increment id generation
    private Long id; // Stores the account id

    // Returns customerId
    // Returns the field value
    private Long customerId; // Stores the customer id

    // Returns accountNumber
    // Returns the field value
    private String accountNumber; // Stores the unique account number

    // Returns accountType
    // Returns the field value
    @Enumerated(EnumType.STRING) // Stores enum as string in database
    private AccountType accountType; // Stores the account type

    // Returns balance
    // Returns the field value
    private BigDecimal balance; // Stores the current balance

    // Returns status
    // Returns the field value
    @Enumerated(EnumType.STRING) // Stores enum as string in database
    private AccountStatus status; // Stores the account status

    private LocalDateTime createdAt; // Stores creation timestamp

    public void setId(Long id) { // Sets id
        this.id = id; // Assigns the incoming value
    }

    public void setCustomerId(Long customerId) { // Sets customerId
        this.customerId = customerId; // Assigns the incoming value
    }

    public void setAccountNumber(String accountNumber) { // Sets accountNumber
        this.accountNumber = accountNumber; // Assigns the incoming value
    }

    public void setAccountType(AccountType accountType) { // Sets accountType
        this.accountType = accountType; // Assigns the incoming value
    }

    public void setBalance(BigDecimal balance) { // Sets balance
        this.balance = balance; // Assigns the incoming value
    }

    public void setStatus(AccountStatus status) { // Sets status
        this.status = status; // Assigns the incoming value
    }

    public void setCreatedAt(LocalDateTime createdAt) { // Sets createdAt
        this.createdAt = createdAt; // Assigns the incoming value
    }
}
