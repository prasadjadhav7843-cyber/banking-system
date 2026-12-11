package com.banking.accountservice.controller;

import com.banking.accountservice.dto.VerifyAccountResponse;
import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.service.AccountService;
import org.springframework.web.bind.annotation.RequestHeader;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @RequestHeader("X-Authenticated-User") String email) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request, email));
    }


    @GetMapping("/me")
    public ResponseEntity<AccountResponse> getMyAccount(
            @RequestHeader("X-Authenticated-User") String email) {

        log.info("Fetching logged-in user's account");

        return ResponseEntity.ok(accountService.getMyAccount(email));
    }


    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse>getAccount(
            @PathVariable("accountNumber") String accountNumber){
        return ResponseEntity.ok(accountService.getAccount(accountNumber));
    }


    @GetMapping("/verify/{accountNumber}")
    public ResponseEntity<VerifyAccountResponse> verifyAccount(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.verifyAccount(accountNumber)
        );
    }


    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal>getBalance(
            @PathVariable("accountNumber") String accountNumber){
        return ResponseEntity.ok(accountService.getBalance(accountNumber));
    }


    @PutMapping("/{accountNumber}/block")
    public ResponseEntity<String>blockAccount(
            @PathVariable("accountNumber") String accountNumber){
        accountService.blockAccount(accountNumber);
        return ResponseEntity.ok("Account blocked Successfully");
    }

    /**
     * SAGA STEP 1- Deduct Balance
     * Called by transaction servicve when transfer is initiated
     */


    @PutMapping("/{accountNumber}/deduct")
    public ResponseEntity<String>deductBalance(
            @PathVariable("accountNumber") String accountNumber,
            @RequestParam("amount") BigDecimal amount){
        accountService.deductBalance(accountNumber, amount);
        return ResponseEntity.ok("Balance deducted Successfully");
    }

    /**
     * SAGA STEP 4 - Compensating transaction endpoint
     * Called by transaction service in two scenarios
     * 1. fraude detected -> refund sender (undo step 1)
     * 2. Transaction completed -> Credit reciever
     */
    @PutMapping("/{accountNumber}/credit")
    public ResponseEntity<String>creditBalance(
            @PathVariable("accountNumber") String accountNumber,
            @RequestParam("amount") BigDecimal amount){
        accountService.creditBalance(accountNumber,amount);
        return ResponseEntity.ok("BALANCE CREDITED SUCCESSFULY");
    }


}
