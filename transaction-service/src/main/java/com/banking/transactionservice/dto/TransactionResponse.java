package com.banking.transactionservice.dto;

import com.banking.transactionservice.entity.TransactionStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    public void setReceiverAccountNumber(String receiverAccountNumber) {
    }

    public void setSenderAccountNumber(String senderAccountNumber) {
    }

    public void setReferenceNumber(String referenceNumber) {
    }

    public void setDescription(String description) {
    }

    public void setStatus(TransactionStatus status) {
    }

    public void setAmount(BigDecimal amount) {
    }

    public void setId(String id) {
    }

    public void setCreatedAt(LocalDateTime createdAt) {
    }

    public void setCompletedAt(LocalDateTime completedAt) {
    }

    public void setFailureReason(String failureReason) {

    }
}
