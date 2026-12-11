
package com.banking.authenticationservice.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRegistrationOtp(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom("SecureBank <no.reply.securebank.com@gmai.com>");
        message.setTo(email);

        message.setSubject("SecureBank - Email Verification OTP");

        message.setText(
                "Hello,\n\n" +
                        "Your SecureBank registration OTP is: " + otp + "\n\n" +
                        "This OTP is valid for 5 minutes.\n\n" +
                        "Please do not share this OTP with anyone.\n\n" +
                        "Regards,\n" +
                        "SecureBank Team"
        );

        mailSender.send(message);
    }
}
