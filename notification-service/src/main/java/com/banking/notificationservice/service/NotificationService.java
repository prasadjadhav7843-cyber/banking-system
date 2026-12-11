
package com.banking.notificationservice.service;

import com.banking.notificationservice.entity.Notification;
import com.banking.notificationservice.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    // OTP GENERATED
    @KafkaListener(topics = "transaction.otp.generated")
    public void consumeOtpGenerated(@Payload Map<String, Object> payload) {
        try {
            String accountNumber = (String) payload.get("accountNumber");
            String transactionId = String.valueOf(payload.get("transactionId"));
            String amount = String.valueOf(payload.get("amount"));
            String reason = String.valueOf(payload.get("reason"));

            sendAlert(
                    accountNumber,
                    "TRANSACTION VERIFICATION REQUIRED",
                    String.format(
                            "Suspicious activity detected. Amount: %s. " +
                                    "Transaction ID: %s. Reason: %s. " +
                                    "Verification is required. Your OTP has been sent through the verification channel.",
                            amount, transactionId, reason
                    )
            );

        } catch (Exception e) {
            log.error("Error processing OTP notification", e);
            throw e;
        }
    }

    // TRANSACTION COMPLETED
    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompleted(
            @Payload Map<String, Object> payload) {

        try {
            String senderAccountNumber =
                    (String) payload.get("senderAccountNumber");

            String receiverAccountNumber =
                    (String) payload.get("receiverAccountNumber");

            String amount = String.valueOf(payload.get("amount"));

            // DEBIT ALERT
            sendAlert(
                    senderAccountNumber,
                    "DEBIT ALERT",
                    String.format(
                            "%s debited from account %s",
                            amount, senderAccountNumber
                    )
            );

            // CREDIT ALERT
            sendAlert(
                    receiverAccountNumber,
                    "CREDIT ALERT",
                    String.format(
                            "%s credited to account %s",
                            amount, receiverAccountNumber
                    )
            );

        } catch (Exception e) {
            log.error("Error processing transaction notification", e);
            throw e;
        }
    }

    // FRAUD DETECTED
    @KafkaListener(topics = "fraud.detected")
    public void consumeFraudDetected(
            @Payload Map<String, Object> payload) {

        try {
            String accountNumber =
                    (String) payload.get("accountNumber");

            String reason = String.valueOf(payload.get("reason"));

            sendAlert(
                    accountNumber,
                    "SUSPICIOUS ACTIVITY DETECTED",
                    String.format(
                            "Suspicious activity detected on account %s. " +
                                    "Reason: %s. Please contact your bank.",
                            accountNumber, reason
                    )
            );

        } catch (Exception e) {
            log.error("Error processing fraud notification", e);
            throw e;
        }
    }

    // TRANSACTION REFUNDED
    @KafkaListener(topics = "transaction.refunded")
    public void consumeTransactionRefunded(
            @Payload Map<String, Object> payload) {

        try {
            String senderAccount =
                    (String) payload.get("senderAccountNumber");

            String amount = String.valueOf(payload.get("amount"));
            String reason = String.valueOf(payload.get("reason"));

            sendAlert(
                    senderAccount,
                    "REFUND PROCESSED",
                    String.format(
                            "Your transaction of %s was cancelled. " +
                                    "Reason: %s. Amount %s has been refunded to account %s.",
                            amount, reason, amount, senderAccount
                    )
            );

        } catch (Exception e) {
            log.error("Error processing refund notification", e);
            throw e;
        }
    }

    // PAYMENT COMPLETED
    @KafkaListener(topics = "payment.completed")
    public void consumePaymentCompleted(
            @Payload Map<String, Object> payload) {

        try {
            String accountNumber =
                    (String) payload.get("accountNumber");

            String amount = String.valueOf(payload.get("amount"));

            sendAlert(
                    accountNumber,
                    "PAYMENT SUCCESSFUL",
                    String.format(
                            "Payment of %s completed successfully. Razorpay ID: %s",
                            amount, payload.get("razorpayPaymentId")
                    )
            );

        } catch (Exception e) {
            log.error("Error processing payment notification", e);
            throw e;
        }
    }

    // PAYMENT FAILED
    @KafkaListener(topics = "payment.failed")
    public void consumePaymentFailed(
            @Payload Map<String, Object> payload) {

        try {
            String accountNumber =
                    (String) payload.get("accountNumber");

            String amount = String.valueOf(payload.get("amount"));

            sendAlert(
                    accountNumber,
                    "PAYMENT FAILED",
                    String.format(
                            "Your payment of %s could not be processed. " +
                                    "Please try again or contact support.",
                            amount
                    )
            );

        } catch (Exception e) {
            log.error("Error processing payment failure notification", e);
            throw e;
        }
    }

    // SAVE NOTIFICATION IN MYSQL
    private void sendAlert(
            String accountNumber,
            String subject,
            String message) {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Account number is required for notification"
            );
        }

        Notification notification = Notification.builder()
                .accountNumber(accountNumber)
                .title(subject)
                .message(message)
                .isRead(false)
                .build();

        notificationRepository.save(notification);

        log.info(
                "Notification saved successfully for account: {}, title: {}",
                accountNumber, subject
        );
    }
}
