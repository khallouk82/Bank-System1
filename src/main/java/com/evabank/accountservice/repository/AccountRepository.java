package com.evabank.accountservice.repository;

import com.evabank.accountservice.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> { // Repository for account persistence
    boolean existsByAccountNumber(String accountNumber); // Checks whether an account number already exists
    List<Account> findByCustomerId(Long customerId);
}
