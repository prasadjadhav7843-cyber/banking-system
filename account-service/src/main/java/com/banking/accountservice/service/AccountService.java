package com.banking.accountservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.banking.accountservice.dto.VerifyAccountResponse;
import com.banking.accountservice.dto.AccountResponse;
import com.banking.accountservice.dto.CreateAccountRequest;
import com.banking.accountservice.entity.Account;
import com.banking.accountservice.entity.AccountStatus;
import com.banking.accountservice.entity.AccountType;
import com.banking.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private static SecureRandom secureRandom= new SecureRandom();


    /**
     * account creation
     * @param request
     * @return
     */
    public AccountResponse createAccount(
            CreateAccountRequest request,
            String authenticatedEmail) {

        log.info("Creating account for: {}", authenticatedEmail);

        // Check whether request email matches logged-in user's email
        if (!authenticatedEmail.equalsIgnoreCase(request.getEmail().trim())) {
            throw new RuntimeException("Email does not match logged-in user");
        }

        // Allow only one bank account per email
        if (accountRepository.existsByEmail(authenticatedEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bank account already exists for this user"
            );
        }

        Account account = new Account();
        account.setAccountHolderName(request.getAccountHolderName());
        account.setEmail(authenticatedEmail);
        account.setPhone(request.getPhone());
        account.setAccountType(request.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(request.getInitialDeposit());
        account.setAccountNumber(generateAccountNumber());

        account.setDailyTransactionLimit(
                request.getAccountType() == AccountType.SAVINGS
                        ? new BigDecimal("100000")
                        : new BigDecimal("500000")
        );

        Account savedAccount = accountRepository.save(account);

        log.info("Account created: {}", savedAccount.getAccountNumber());

        return mapToResponse(savedAccount);
    }

    /**
     * get account by account number
     *
     */
    public AccountResponse getAccount(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        return mapToResponse(account);
    }

    /**
     * VERIFY RECIEVER ACCOUNT INTERNALLY
     * @param accountNumber
     * @return
     */
    public VerifyAccountResponse verifyAccount(String accountNumber) {

        return accountRepository.findByAccountNumber(accountNumber)
                .map(account -> new VerifyAccountResponse(
                        true,
                        account.getAccountNumber(),
                        account.getAccountHolderName(),
                        account.getStatus(),
                        "Account found"
                ))
                .orElseGet(() -> new VerifyAccountResponse(
                        false,
                        accountNumber,
                        null,
                        null,
                        "Account not found"
                ));
    }



    /**
     * Get account details of the logged-in user using email.
     */
    public AccountResponse getMyAccount(String email) {

        log.info("Fetching account for logged-in user: {}", email);

        Account account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Bank account not found"
                ));

        return mapToResponse(account);
    }


    /**
     * get balance by account number
     * @param accountNumber
     * @return
     */
    public BigDecimal getBalance(String accountNumber){
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        return account.getBalance();
    }


    /**
     * Block account - called by fraud detection service via kafka
     * @param accountNumber
     */
    public void blockAccount(String accountNumber){
        log.info("Blocking account:{}",accountNumber);
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));
        account.setStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);
        log.info("Account blocked:{}",accountNumber);
    }

    /**
     * deduct balance from sender account.
     * called by transaction service
     * @param accountNumber
     * @param amount
     */
    public void deductBalance(String accountNumber, BigDecimal amount){
        log.info("Deducting balance {} from account:{}",amount,accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        if(account.getStatus() !=AccountStatus.ACTIVE){
            throw new RuntimeException("Account is not active");
        }

        if(account.getBalance().compareTo(amount)<0){
            throw new RuntimeException("Insufficient funds for account"+ accountNumber);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        log.info("Balance updated> New Balance:{}",account.getBalance());

    }

    /**
     * credit balance
     * called by transaction service
     * @param accountNumber
     * @param amount
     */
    public void creditBalance(String accountNumber, BigDecimal amount){
        log.info("Crediting {} to account:{}",amount, accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        log.info("Amount creadited.New Balance:{}",account.getBalance());

    }

    /**
     *     Generated account number
     */

    private String generateAccountNumber(){
        String accountNumber;

        do{

            long number = secureRandom.nextLong(1_000_000_000_000L);
            accountNumber = String.format("%012d",number);
        }while(accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }



    private AccountResponse mapToResponse(Account account){
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());

        response.setAccountNumber(account.getAccountNumber());
        response.setAccountHolderName(account.getAccountHolderName());
        response.setEmail(account.getEmail());
        response.setPhone(account.getPhone());
        response.setAccountType(account.getAccountType());
        response.setStatus(account.getStatus());
        response.setBalance(account.getBalance());
        response.setDailyTransactionLimit(account.getDailyTransactionLimit());
        response.setCreatedAt(account.getCreatedAt());

        return response;

    }


}
