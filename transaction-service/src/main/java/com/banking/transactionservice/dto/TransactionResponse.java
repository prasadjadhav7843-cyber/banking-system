package com.banking.transactionservice.dto;

import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.entity.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
   private String Id;
   private String SenderAccountNumber;
   private String ReceiverAccountNumber;
   private BigDecimal Amount;
   private TransactionType TransactionType;
   private TransactionStatus TransactionStatus;
   private String description;
   private String failureReason;
   private String referenceNumber;
   private LocalDateTime CreatedAt;
   private LocalDateTime CompletedAt;
}
