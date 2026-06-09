package com.evabank.accountservice.dto;

import com.evabank.accountservice.enums.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class CreatAccountRequest {
    // Sets customerId
    // Assigns the incoming value
    // Returns customerId
    // Returns the field value
    @NotNull // Ensures customerId is provided
    private Long customerId; // Stores the customer identifier

    // Sets accountType
    // Assigns the incoming value
    // Returns accountType
    // Returns the field value
    @NotNull // Ensures accountType is provided
    private AccountType accountType; // Stores the requested account type

    // Sets initialBalance
    // Assigns the incoming value
    // Returns initialBalance
    // Returns the field value
    @NotNull // Ensures initialBalance is provided
    @DecimalMin(value = "0.0", inclusive = true) // Rejects negative balances
    private BigDecimal initialBalance; // Stores the opening balance

}