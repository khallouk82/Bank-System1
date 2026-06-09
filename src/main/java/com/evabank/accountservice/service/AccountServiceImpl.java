package com.evabank.accountservice.service; // Must match your folder structure and other files
import com.evabank.accountservice.dto.AccountResponse;
import com.evabank.accountservice.dto.CreatAccountRequest;
import com.evabank.accountservice.entity.Account;
import com.evabank.accountservice.enums.AccountStatus;
import com.evabank.accountservice.repository.AccountRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service // Marks this class as a Spring service
public class AccountServiceImpl implements AccountService { // Implements account service

    private final AccountRepository accountRepository; // Repository dependency
    private final RedisTemplate<String, Object> redisTemplate;


    public AccountServiceImpl(AccountRepository accountRepository, RedisTemplate<String, Object> redisTemplate) {
        this.accountRepository = accountRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
// Fetches all accounts that belong to the given customer id
        List<Account> accounts = accountRepository.findByCustomerId(customerId);

        // Converts the account entity list into account response DTO list
        return accounts.stream()
                // Maps each Account entity into AccountResponse DTO
                .map(account -> {
                    // Creates a new response object
                    AccountResponse response = new AccountResponse();

                    // Sets the account id in the response
                    response.setAccountId(account.getId());

                    // Sets the account number in the response
                    response.setAccountNumber(account.getAccountNumber());

                    // Sets the account type in the response
                    response.setAccountType(account.getAccountType());

                    // Sets the balance in the response
                    response.setBalance(account.getBalance());

                    // Sets the status in the response
                    response.setStatus(account.getStatus());

                    // Returns the mapped response object
                    return response;
                })
                // Converts the stream result into a list
                .toList();
    }


    @Override // Marks overridden method
    public AccountResponse createAccount(CreatAccountRequest request) { // Creates a new account
        if (request.getInitialBalance().signum() < 0) { // Checks if balance is negative
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Initial balance cannot be negative"); // Returns 400 error
        }

        Account account = new Account(); // Creates new account entity
        account.setCustomerId(request.getCustomerId()); // Sets customer id
        account.setAccountType(request.getAccountType()); // Sets account type
        account.setBalance(request.getInitialBalance()); // Sets initial balance
        account.setStatus(AccountStatus.ACTIVE); // Sets default status
        account.setCreatedAt(LocalDateTime.now()); // Sets creation time
        account.setAccountNumber(generateUniqueAccountNumber()); // Sets unique account number

        Account savedAccount = accountRepository.save(account); // Persists account

        AccountResponse response = new AccountResponse(); // Creates response DTO
        response.setAccountId(savedAccount.getId()); // Maps id
        response.setAccountNumber(savedAccount.getAccountNumber()); // Maps account number
        response.setAccountType(savedAccount.getAccountType()); // Maps account type
        response.setBalance(savedAccount.getBalance()); // Maps balance
        response.setStatus(savedAccount.getStatus()); // Maps status
        response.setCreatedAt(savedAccount.getCreatedAt()); // Maps createdAt

        return response; // Returns response
    }

    private String generateUniqueAccountNumber() { // Generates a unique account number
        String accountNumber; // Holds generated account number

        do { // Repeats until unique value is found
            accountNumber = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(); // Generates 12 char account number
        } while (accountRepository.existsByAccountNumber(accountNumber)); // Checks uniqueness

        return accountNumber; // Returns unique account number
    }
    @Override
    public BigDecimal getAccountSummary(Long customerId) {
        // Fetches all accounts for the given customer id
        List<Account> accounts = accountRepository.findByCustomerId(customerId);

        // Sums all account balances and returns the total
        return accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    @Override
    public void updateBalance(Long accountId, BigDecimal newBalance) {
        // Fetches the account by id or throws exception if not found
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Updates the account balance with the new value
        account.setBalance(newBalance);

        // Saves the updated account entity
        accountRepository.save(account);

        // Deletes the cached account summary for the customer
        redisTemplate.delete("account_summary::" + account.getCustomerId());
    }
}