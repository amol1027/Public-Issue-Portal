package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.model.Issue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:noreply@portal.com}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendResolutionNotification(String toEmail, Issue issue) {
        if (!mailEnabled) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Your Issue Has Been Resolved — #" + issue.getId());
            message.setText(
                "Hello,\n\n" +
                "We're pleased to inform you that your issue has been resolved.\n\n" +
                "Issue: " + issue.getTitle() + "\n" +
                "Resolution Note: " + issue.getResolutionNote() + "\n\n" +
                "Thank you for using the Public Issue Portal.\n" +
                "— Portal Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            // Log and swallow — email is optional
            System.err.println("[EmailService] Failed to send notification: " + e.getMessage());
        }
    }
}
