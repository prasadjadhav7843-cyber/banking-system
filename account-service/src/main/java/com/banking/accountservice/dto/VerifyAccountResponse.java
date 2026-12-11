package com.banking.accountservice.dto;

import com.banking.accountservice.entity.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyAccountResponse {

    private boolean exists;
    private String accountNumber;
    private String accountHolderName;
    private AccountStatus status;
    private String message;
}