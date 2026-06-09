package com.evabank.accountservice;


import com.evabank.accountservice.controller.AccountController;
import com.evabank.accountservice.dto.AccountResponse; // Imports the response DTO
import com.evabank.accountservice.dto.CreatAccountRequest; // Imports the create request DTO
import com.evabank.accountservice.enums.AccountType;
import com.evabank.accountservice.service.AccountService; // Imports the service dependency
import com.fasterxml.jackson.databind.ObjectMapper; // Imports Jackson for JSON serialization
import org.junit.jupiter.api.Test; // Imports JUnit test annotation
import org.springframework.beans.factory.annotation.Autowired; // Injects Spring beans into the test
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType; // Provides media type constants
import org.springframework.security.test.context.support.WithMockUser; // Mocks authenticated users
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc; // Performs HTTP requests in tests


import java.math.BigDecimal; // Imports BigDecimal for money values
import java.util.List; // Imports List
import static org.mockito.ArgumentMatchers.any; // Matches any argument in Mockito
import static org.mockito.Mockito.when; // Stubs Mockito calls
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get; // Builds GET requests
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // Builds POST requests
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath; // Verifies JSON fields
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // Verifies HTTP status

@WebMvcTest(AccountController.class)// Loads only the AccountController and MVC infra
public class AccountControllerTest { // Starts the controller test class

    @Autowired
    private MockMvc mockMvc; // Injects MockMvc for request execution

    private ObjectMapper objectMapper; // Injects ObjectMapper for request JSON conversion

    @MockitoBean
    private AccountService accountService; // Mocks the service used by the controller

    @Test
    @WithMockUser(roles = "ADMIN") // Simulates an ADMIN user required by @PreAuthorize
    void createAccount_shouldReturn201AndAccountBody() throws Exception { // Tests happy path account creation
        CreatAccountRequest request = new CreatAccountRequest(); // Creates request payload
        request.setCustomerId(1L); // Sets customer id
        request.setAccountType(AccountType.SAVINGS); // Sets account type
        request.setInitialBalance(new BigDecimal("1000.00")); // Sets valid initial balance

        AccountResponse response = new AccountResponse(); // Creates mocked service response
        response.setAccountId(10L);// Sets returned account id
        response.setAccountId(1L);// Sets returned customer id
        response.setBalance(new BigDecimal("1000.00")); // Sets returned balance
        response.setAccountType(AccountType.SAVINGS); // Sets returned account type

        when(accountService.createAccount(any(CreatAccountRequest.class))).thenReturn(response); // Mocks service create call

        mockMvc.perform(post("/api/accounts") // Performs POST to create endpoint
                        .contentType(MediaType.APPLICATION_JSON) // Marks body as JSON
                        .content(objectMapper.writeValueAsString(request))) // Serializes request to JSON
                .andExpect(status().isCreated()) // Expects HTTP 201
                .andExpect(jsonPath("$.id").value(10L)) // Verifies account id
                .andExpect(jsonPath("$.customerId").value(1L)) // Verifies customer id
                .andExpect(jsonPath("$.balance").value(1000.00)) // Verifies balance
                .andExpect(jsonPath("$.accountType").value("SAVINGS")); // Verifies account type
    } // Ends happy path test

    @Test
    @WithMockUser(roles = "ADMIN") // Simulates ADMIN so validation is what fails
    void createAccount_shouldReturn400ForNegativeInitialBalance() throws Exception { // Tests invalid negative balance
        CreatAccountRequest request = new CreatAccountRequest(); // Creates invalid request
        request.setCustomerId(1L); // Sets customer id
        request.setAccountType(AccountType.SAVINGS); // Sets account type
        request.setInitialBalance(new BigDecimal("-10.00")); // Sets invalid negative balance

        mockMvc.perform(post("/api/accounts") // Performs POST to create endpoint
                        .contentType(MediaType.APPLICATION_JSON) // Marks body as JSON
                        .content(objectMapper.writeValueAsString(request))) // Serializes invalid request
                .andExpect(status().isBadRequest()); // Expects HTTP 400 from bean validation
    } // Ends negative balance test

    @Test
    @WithMockUser // Simulates an authenticated user for retrieval
    void getAccountsByCustomer_shouldReturnList() throws Exception { // Tests fetching accounts by customer
        AccountResponse first = new AccountResponse(); // Creates first mocked account
        first.setAccountId(10L);// Sets first account id
        first.setAccountId(7L);// Sets customer id
        first.setAccountType(AccountType.SAVINGS); // Sets first type

        AccountResponse second = new AccountResponse(); // Creates second mocked account
        second.setAccountId(2L); // Sets second account id
        second.setBalance(new BigDecimal("250.00")); // Sets second balance
        second.setAccountType(AccountType.SAVINGS); // Sets second type

        when(accountService.getAccountsByCustomerId(7L)).thenReturn(List.of(first, second)); // Mocks service list call

        mockMvc.perform(get("/api/accounts/customer/7")) // Performs GET by customer id
                .andExpect(status().isOk()) // Expects HTTP 200
                .andExpect(jsonPath("$.length()").value(2)) // Verifies list size
                .andExpect(jsonPath("$[0].id").value(1L)) // Verifies first account id
                .andExpect(jsonPath("$[1].id").value(2L)); // Verifies second account id
    } // Ends list retrieval test

    @Test
    @WithMockUser // Simulates an authenticated user for summary endpoint
    void getAccountSummary_shouldReturnCorrectTotalBalance() throws Exception { // Tests summary endpoint total balance
        when(accountService.getAccountSummary(7L)).thenReturn(new BigDecimal("350.00")); // Mocks computed total balance

        mockMvc.perform(get("/api/accounts/customer/7/summary")) // Performs GET to summary endpoint
                .andExpect(status().isOk()) // Expects HTTP 200
                .andExpect(jsonPath("$.totalBalance").value(350.00)); // Verifies total balance field
    } // Ends summary test
} // Ends controller test class