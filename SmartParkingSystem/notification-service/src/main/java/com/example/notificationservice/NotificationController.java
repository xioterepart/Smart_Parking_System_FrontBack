// notification-service/src/main/java/com/example/notificationservice/NotificationController.java
package com.example.notificationservice;

import com.example.notificationservice.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * REST Controller for sending notifications (SMS via external API, Email via JavaMail).
 */
@RestController
@RequestMapping("/notify")
public class NotificationController {

    // WebClient for non-blocking HTTP calls to external APIs (like Twilio mock)
    private final WebClient webClient = WebClient.create();

    // Inject the new EmailService
    @Autowired
    private EmailService emailService;

    // DTO for SMS requests
    public static class SmsRequest {
        public String to;
        public String message;
    }

    // DTO for Email requests
    public static class EmailRequest {
        public String to;
        public String subject;
        public String message;
    }

    /**
     * Sends an SMS notification by making an HTTP POST request to an external mock API.
     * * @param req The SMS request data (to, message).
     * @return A reactive Mono containing the HTTP response entity.
     */
    @PostMapping("/sms")
    public Mono<ResponseEntity<String>> sendSms(@RequestBody SmsRequest req) {
        // Replace the URL below with Twilio API endpoint and proper auth when ready.
        String externalApi = "https://example.com/mock-sms-api/send";

        return webClient.post()
                .uri(externalApi)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(String.class)
                .map(body -> ResponseEntity.ok("SMS sent successfully (Mock API Response): " + body))
                .onErrorResume(e -> {
                    // Log the error and return a 500 response
                    System.err.println("Error calling external SMS API: " + e.getMessage());
                    return Mono.just(ResponseEntity.status(500).body("Error sending SMS: " + e.getMessage()));
                });
    }

    /**
     * Sends an email notification using the configured JavaMailSender (SMTP protocol).
     * * @param req The Email request data (to, subject, message).
     * @return An HTTP response entity indicating success or failure.
     */
    @PostMapping("/email")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequest req) {
        try {
            emailService.sendSimpleEmail(req.to, req.subject, req.message);
            return ResponseEntity.ok("Email sent successfully to: " + req.to);
        } catch (MailException e) {
            // Catch specific mail exceptions (e.g., bad address, failed authentication)
            System.err.println("MailException occurred: " + e.getMessage());
            return ResponseEntity.status(500).body("Error sending email: Check mail configuration and credentials. Details: " + e.getMessage());
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            System.err.println("Unexpected error: " + e.getMessage());
            return ResponseEntity.status(500).body("An unexpected error occurred while sending email: " + e.getMessage());
        }
    }
}