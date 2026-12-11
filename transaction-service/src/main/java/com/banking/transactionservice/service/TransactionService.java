package com.banking.transactionservice.service;



import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.banking.transactionservice.dto.AccountLookupResponse;
import com.banking.transactionservice.Client.AccountServiceClient;
import com.banking.transactionservice.dto.TransactionResponse;
import com.banking.transactionservice.dto.TransferRequest;
import com.banking.transactionservice.entity.Transaction;
import com.banking.transactionservice.entity.TransactionStatus;
import com.banking.transactionservice.entity.TransactionType;
import com.banking.transactionservice.event.TransactionCompletedEvent;
import com.banking.transactionservice.event.TransactionInitiatedEvent;
import com.banking.transactionservice.repository.TransactionRepository;

import java.util.*;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisTemplate<String, String> redisTemplate;

    private final String TRANSACTION_INITIATED_TOPIC = "transaction.initiated";
    private final String TRANSACTION_COMPLETED_TOPIC = "transaction.completed";
    private final String TRANSACTION_REFUNDED_TOPIC = "transaction.refunded";
    private final String FRAUD_DETECTED_TOPIC = "fraud.detected";


    /**
     * SAGA STEP - 1: Initiate transfer
     * Deducts from sender via feign.
     * Saves transaction as PROCESSING.
     * Publish event to kafka for fraud check
     * Returns.
     *
     * @param request
     * @return
     */
    public TransactionResponse transfer(TransferRequest request){

        if (Objects.equals(
                request.getSenderAccountNumber(),
                request.getReceiverAccountNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot transfer money to your own account"
            );
        }

        log.info("SAGA START - Transfer: {} ->{} amount: {}",
                request.getSenderAccountNumber(),
                request.getReceiverAccountNumber(),
                request.getAmount());




        //SAGA STEP 1:Deduct from sender
        accountServiceClient.deductBalance(
                request.getSenderAccountNumber(),
                request.getAmount());

        Transaction transaction = new Transaction();
        transaction.setSenderAccountNumber(request.getSenderAccountNumber());
        transaction.setReceiverAccountNumber(request.getReceiverAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.PROCESSING);
        transaction.setDescription(request.getDescription());
        transaction.setReferenceNumber(UUID.randomUUID().toString());

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction saved as PROCESSING: {}", savedTransaction.getId());

        //SAGA STEP -2:PUBLISH for fraud check
        TransactionInitiatedEvent event = new TransactionInitiatedEvent(
        savedTransaction.getId(),
        savedTransaction.getSenderAccountNumber(),
        savedTransaction.getReceiverAccountNumber(),
        savedTransaction.getAmount(),
        savedTransaction.getDescription()
        );

        kafkaTemplate.send(TRANSACTION_INITIATED_TOPIC, savedTransaction.getId(), event);
        log.info("SAGA STEP 2 - TransactionInitiatedEvent published:  {}", savedTransaction.getId());

        return mapToResponse(savedTransaction);
    }

    public TransactionResponse getTransaction(String transactionId){
        return mapToResponse(transactionRepository.findById(transactionId)
                .orElseThrow(()-> new RuntimeException("Transaction not found"+transactionId)));
    }

    public List<TransactionResponse> getTransactionHistory(String accountNumber){
        return transactionRepository
                .findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> getMyTransactionHistory(String email) {

        // 1. Get logged-in user's account details
        AccountLookupResponse account =
                accountServiceClient.getMyAccount(email);

        String accountNumber = account.accountNumber();

        // 2. Fetch sent transactions
        List<Transaction> sent =
                transactionRepository
                        .findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber);

        // 3. Fetch received transactions
        List<Transaction> received =
                transactionRepository
                        .findByReceiverAccountNumberOrderByCreatedAtDesc(accountNumber);

        // 4. Combine both lists and sort by latest date
        return Stream.concat(sent.stream(), received.stream())
                .sorted(Comparator.comparing(
                        Transaction::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .map(this::mapToResponse)
                .toList();
    }


    public TransactionResponse getMyTransactionById(
            String transactionId,
            String email) {

        // Get logged-in user's account
        AccountLookupResponse account =
                accountServiceClient.getMyAccount(email);

        String accountNumber = account.accountNumber();

        // Find transaction
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found"
                ));

        // Verify transaction ownership
        boolean isOwner =
                accountNumber.equals(transaction.getSenderAccountNumber())
                        || accountNumber.equals(transaction.getReceiverAccountNumber());

        if (!isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Transaction not found"
            );
        }

        return mapToResponse(transaction);
    }


    public TransactionResponse verifyOTP(String transactionId, String otp){
        log.info("OTP verification for the transaction: {}",transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(()-> new RuntimeException("Transaction not found"+transactionId));

        String otpKey ="verification:otp"+transactionId;
        String storedOtp=redisTemplate.opsForValue().get(otpKey);

        if(storedOtp == null){
            //OTP EXPIRED
            log.warn("OTP expired for transaction: {}",transactionId);
            compensateTransaction(transaction,"OTP expired - transaction cancelled and amount refunded", transaction.getFailureReason());
            return mapToResponse(transaction);
        }
        if(!storedOtp.equals(otp)){
            //BLOCK ACCOUNT AND REFUND
            log.warn("Wrong OTP - blocking account and refunding:{}",transactionId);
            blockAccountAndCompensate(transaction,
                    "Wrong OTP entered - transaction cancelled,"+
                    "account blocked for security");

            return mapToResponse(transaction);
        }
        //OTP correct - complete transaction
        log.info("OTP verified - completing transaction:{},",transactionId);
        redisTemplate.delete(otpKey);
        completeTransaction(transaction);
        return mapToResponse(transaction);
    }

    private void compensateTransaction(Transaction transaction, String message, String reason) {
        log.info("SAGA COMPENSATION - refunding: {} amount:{}",transaction.getSenderAccountNumber(),transaction.getAmount());

        //Creadit money back to sender SYNCRONOUSLY
        accountServiceClient.creditBalance(
                transaction.getSenderAccountNumber(),
                transaction.getAmount());
        transaction.setStatus(TransactionStatus.FLAGGED);
        transaction.setFailureReason(reason+"- SAGA COMPENSATION executed, amount refunded at "+ LocalDateTime.now());

        transactionRepository.save(transaction);

        //PUBLISH refund event - Notification service will alert user
        Map<String, Object> refundEvent = new HashMap<>();
        refundEvent.put("transactionId", transaction.getId());
        refundEvent.put("senderAccountNumber", transaction.getSenderAccountNumber());
        refundEvent.put("amount", transaction.getAmount());
        refundEvent.put("reason", reason);

        kafkaTemplate.send(TRANSACTION_REFUNDED_TOPIC,transaction.getId(),refundEvent);
        log.info("SAGA COMPENSATION COMPLETED - {} refunded to {}",transaction.getAmount(),transaction.getSenderAccountNumber());


    }

    private void blockAccountAndCompensate(Transaction transaction,  String reason) {

        //publish fraude.detected -> Account service will block account
        Map<String, Object> fraudEvent = new HashMap<>();
        fraudEvent.put("transactionId", transaction.getId());
        fraudEvent.put("AccountNumber", transaction.getSenderAccountNumber());
        fraudEvent.put("reason", reason);

        kafkaTemplate.send("FRAUD_DETECTED_TOPIC",transaction.getSenderAccountNumber(),fraudEvent);
        log.warn("fraude.detected published - account: {} will be blocked, kindlly contact to bank",transaction.getSenderAccountNumber());

        // SAGA COMPENSATION -refund sender
        transaction.getSenderAccountNumber();

    }

    private void completeTransaction(Transaction transaction) {
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        TransactionCompletedEvent completedEvent = new TransactionCompletedEvent(
        transaction.getId(),
        transaction.getSenderAccountNumber(),
        transaction.getReceiverAccountNumber(),
        transaction.getAmount(),
        transaction.getDescription());

        kafkaTemplate.send(TRANSACTION_COMPLETED_TOPIC,transaction.getId(),completedEvent);
        log.info("SAGA COMPLETE - Transaction {} completed", transaction.getId());

    }

    public void processCleanResult(String transactionId){
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(()-> new RuntimeException("Transaction not found"+transactionId));

        if(transaction.getStatus()!= TransactionStatus.PROCESSING){
            log.warn("Transaction {} not PROCESSING - skipping",transactionId);
            return;
        }
        completeTransaction(transaction);
    }



    private TransactionResponse mapToResponse(Transaction transaction){

       TransactionResponse response = new TransactionResponse();
       response.setId(transaction.getId());
       response.setSenderAccountNumber(transaction.getSenderAccountNumber());
       response.setReceiverAccountNumber(transaction.getReceiverAccountNumber());
       response.setAmount(transaction.getAmount());
       response.setTransactionType(transaction.getType());
       response.setTransactionStatus(transaction.getStatus());
       response.setDescription(transaction.getDescription());
       response.setReferenceNumber(transaction.getReferenceNumber());
       response.setFailureReason(transaction.getFailureReason());
       response.setCreatedAt(transaction.getCreatedAt());
       response.setCompletedAt(transaction.getCompletedAt());


       return response;
    }



}
