package com.notesbuddy.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${notesbuddy.smtp.sender}")
    private String sender;

    public void sendOtpEmail(String to, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(sender);
            helper.setTo(to);
            helper.setSubject("Your Login OTP");
            helper.setText("<p>Your OTP code is: <strong>" + otp
                    + "</strong>. It will expire in 10 minutes.</p>", true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Error sending OTP email to {}", to, e);
            throw new RuntimeException("Error in sending verification email");
        }
    }
}
