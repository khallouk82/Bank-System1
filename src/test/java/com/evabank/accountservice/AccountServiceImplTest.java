package com.evabank.accountservice; // Defines the service test package

import com.evabank.accountservice.entity.Account; // Imports account entity
import com.evabank.accountservice.repository.AccountRepository; // Imports repository dependency
import com.evabank.accountservice.service.AccountServiceImpl;
import org.junit.jupiter.api.Test; // Imports JUnit test annotation
import org.junit.jupiter.api.extension.ExtendWith; // Imports extension support
import org.mockito.InjectMocks; // Injects mocks into the class under test
import org.mockito.Mock; // Declares Mockito mocks
import org.mockito.junit.jupiter.MockitoExtension; // Enables Mockito in JUnit 5
import org.springframework.data.redis.core.RedisTemplate; // Imports Redis template
import org.springframework.data.redis.core.ValueOperations; // Imports Redis value operations

import java.math.BigDecimal; // Imports BigDecimal
import java.util.List; // Imports List
import java.util.Optional; // Imports Optional

import static org.junit.jupiter.api.Assertions.assertEquals; // Imports equality assertion
import static org.mockito.ArgumentMatchers.any; // Matches any argument
import static org.mockito.Mockito.verify; // Verifies Mockito interactions
import static org.mockito.Mockito.when; // Stubs Mockito behavior

@ExtendWith(MockitoExtension.class) // Enables Mockito for this test class
class AccountServiceImplTest { // Starts the service test class

    @Mock
    private AccountRepository accountRepository; // Mocks the repository

    @Mock
    private RedisTemplate<String, Object> redisTemplate; // Mocks Redis template used for cache operations

    @InjectMocks
    private AccountServiceImpl accountService; // Injects mocks into the service under test

    @Test
    void getAccountSummary_shouldReturnCorrectTotalBalance() { // Tests service summary calculation
        Account first = new Account(); // Creates first account entity
        first.setCustomerId(7L); // Sets customer id
        first.setBalance(new BigDecimal("100.00")); // Sets first balance

        Account second = new Account(); // Creates second account entity
        second.setCustomerId(7L); // Sets customer id
        second.setBalance(new BigDecimal("250.00")); // Sets second balance

        when(accountRepository.findByCustomerId(7L)).thenReturn(List.of(first, second)); // Mocks repository lookup

        BigDecimal total = accountService.getAccountSummary(7L); // Calls the service method under test

        assertEquals(new BigDecimal("350.00"), total); // Verifies the total balance is correct
    } // Ends summary calculation test

    @Test
    void updateBalance_shouldEvictCacheKeyAfterUpdate() { // Tests cache eviction after balance update
        Account account = new Account(); // Creates an existing account entity
        account.setId(5L); // Sets account id
        account.setCustomerId(7L); // Sets customer id
        account.setBalance(new BigDecimal("100.00")); // Sets current balance

        when(accountRepository.findById(5L)).thenReturn(Optional.of(account)); // Mocks repository find by id
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0)); // Returns saved entity

        accountService.updateBalance(5L, new BigDecimal("150.00")); // Calls update balance method

        verify(accountRepository).save(any(Account.class)); // Verifies account was saved
        verify(redisTemplate).delete("account_summary::7"); // Verifies the expected cache key was deleted
    } // Ends cache eviction test
} // Ends service test class
