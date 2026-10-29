package com.banking.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    @KafkaListener(topics = "transaction.otp.generated")

    public void consumeOtpGenerated(@Payload Map<String, Object>payload){

        try {
            String accountNumber = (String) payload.get("accountNumber");
            String otp = (String) payload.get("otp");
            String transactionId = (String) payload.get("transactionId");
            String amount = payload.get("amount").toString();
            String reason = (String) payload.get("reason");

            sendAlert(accountNumber,"TRANSACTION VERIFICATION REQUIRED",
                    String.format("Suspicious activity detected on your account" +
                    "Reason: %s" +"The amount is %s" + "A transaction of %s pending verification" +
                    "Your OTP is:%s "+" VAlid for 5 minutes." +
                    "If this wasn't you, please contact bank.",
                            reason,amount,transactionId,otp));

        }
        catch(Exception e){
                log.error("Error sending OTP notification:{}",e.getMessage());

            }
    }

    @KafkaListener(topics = "transaction.completed")
    public void consumeTransactionCompleted(
            @Payload Map<String, Object> payload){
        try {
            String senderAccountNumber = (String) payload.get("senderAccountNumber");
            String receiverAccountNumber = (String) payload.get("receiverAccountNumber");
            String amount =  payload.get("amount").toString();

            //DEBIT ALERT
            sendAlert(senderAccountNumber,"DEBIT ALERT",String.format(
                            "%s debited from account %s",amount,senderAccountNumber));

            //CREDIT  ALERT
            sendAlert(receiverAccountNumber,"CREDIT ALERT",String.format(
                    "%s credited from account %s",amount,receiverAccountNumber));

        }
        catch(Exception e){
            log.error("Error sending transaction  notification:{}",e.getMessage());
        }
    }

    @KafkaListener(topics= "fraud.detected")
    public void consumeFraudDetected(
            @Payload Map<String, Object> payload){
        try {

            String accountNumber = (String) payload.get("accountNumber");
            String reason = (String) payload.get("reason");

            sendAlert(accountNumber,"SUSPICIOUS ACTIVITY DETECTED ",
                    String.format(
                            "Your account %s has been blocked. "+
                             "Reason: %s. " +
                             "Please contact your bank imediately.",
                            accountNumber,reason  ));

        }
        catch(Exception e){
            log.error("Error sending fraud alert",e.getMessage());
        }
    }

    @KafkaListener(topics= "transaction.refunded")
    public void consumeTransactionRefunded(
            @Payload Map<String, Object> payload){
        try {
            String senderAccount = (String) payload.get("senderAccountNumber");
            String amount= payload.get("amount").toString();
            String reason = (String) payload.get("reason");

            sendAlert(senderAccount,"REFUND PROCESSED",
                    String.format(
                            "Your transaction of %s was cancelled."+
                                    " Reason: %s. " +
                             "%s has been refunded to account %s.",amount,reason,amount,senderAccount));

        }
        catch(Exception e){
            log.error("Error sending transaction refunded notification: {}",e.getMessage());
        }
    }


    @KafkaListener(topics= "payment.completed")
    public void consumePaymentCompleted(
            @Payload Map<String, Object> payload){
        try {
            String accountNumber = (String) payload.get("accountNumber");
            String amount = payload.get("amount").toString();

            sendAlert(accountNumber,"PAYMENT SUCCESSFULL",
                    String.format(
                            "Payment of %s completed. "+
                             "Razorpay Id:%s",amount,payload.get("razorpayPaymentId")));

        }
        catch(Exception e){
            log.error("Error sending payment notification: {}",e.getMessage());
        }

    }

    @KafkaListener(topics ="payment.failed")
    public void consumePaymentFailed(
            @Payload Map<String, Object> payload){
        try {
            String accountNumber = (String) payload.get("accountNumber");
            String amount = payload.get("amount").toString();

            sendAlert(accountNumber,"PAYMENT FAILED",
                    String.format(
                            "Your payment of %s could not be processed. "+
                             "Please try again or contact support.",amount
                    ));
        }
        catch(Exception e){
            log.error("Error sending payment failure notification: {}",e.getMessage());
        }
    }



    private void sendAlert(String accountNumber,
                           String subject,String message) {
        log.info("-----------------------------------------------------");
        log.info("Account : {}", accountNumber);
        log.info("Subject : {}", subject);
        log.info("Message : {}", message);
        log.info("----------------------------------------------------");


    }








    }

