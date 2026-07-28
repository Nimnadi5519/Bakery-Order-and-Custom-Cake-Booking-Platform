package com.example.bakeryproject.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class OtpEmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public OtpEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String toEmail, String otp) {
        if (fromEmail == null || fromEmail.trim().isEmpty()) {
            throw new IllegalStateException("MAIL_USERNAME is not configured");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Sweet Crumbs Bakery Password Reset OTP");
        message.setText("Your password reset OTP code is: " + otp + "\n\nThis code will expire in 5 minutes.");
        mailSender.send(message);
    }
}
