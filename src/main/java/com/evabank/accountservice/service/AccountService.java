package com.evabank.accountservice.service;
import com.evabank.accountservice.dto.CreatAccountRequest; // Imports request DTO

import java.util.List;
import com.evabank.accountservice.dto.AccountResponse;

import java.math.BigDecimal;

public interface AccountService {
    List<AccountResponse> getAccountsByCustomerId(Long customerId);
    AccountResponse createAccount(CreatAccountRequest request); // Declares account creation use case
    BigDecimal getAccountSummary(Long customerId);
    void updateBalance(Long accountId, BigDecimal newBalance);



}
