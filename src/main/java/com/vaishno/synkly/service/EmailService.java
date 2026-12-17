
package com.vaishno.synkly.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String recipientEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recipientEmail);
        message.setSubject("Synkly - Email Verification OTP");

        message.setText(
                "Hello!\n\n" +
                        "Welcome to Synkly!\n\n" +
                        "Your email verification OTP is: " + otp + "\n\n" +
                        "This OTP is valid for 90 seconds.\n" +
                        "You have a maximum of 2 attempts to enter the correct OTP.\n\n" +
                        "Please do not share this code with anyone.\n\n" +
                        "Regards,\nSynkly Team"
        );

        mailSender.send(message);
    }
}
