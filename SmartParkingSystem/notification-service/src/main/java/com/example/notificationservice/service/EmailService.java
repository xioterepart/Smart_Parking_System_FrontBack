package com.example.notificationservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Service component responsible for sending emails using Spring's JavaMailSender.
 * This class uses the SMTP configuration (host, port, username, password)
 * defined in application.properties.
 */
@Service
public class EmailService {

    // Spring Boot automatically configures and injects the JavaMailSender bean
    @Autowired
    private JavaMailSender mailSender;

    // Injects the configured sender email address for the 'From' field
    @Value("${spring.mail.username}")
    private String senderEmail;

    /**
     * Sends a simple, plain text email.
     *
     * @param to The recipient's email address.
     * @param subject The email subject line.
     * @param body The email body content (plain text).
     * @throws MailException If the email could not be sent (e.g., connection issue, bad credential).
     */
    public void sendSimpleEmail(String to, String subject, String body) throws MailException {
        // Create a new email message object
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail); // Set the sender's address
        message.setTo(to);            // Set the recipient's address
        message.setSubject(subject);  // Set the subject
        message.setText(body);        // Set the plain text body

        // Send the message using the configured mail sender
        mailSender.send(message);
    }
}