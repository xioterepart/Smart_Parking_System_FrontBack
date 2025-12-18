package com.example.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Notification Service microservice.
 * This service handles sending SMS (via WebClient to an external API)
 * and Email (via JavaMailSender/SMTP).
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
        System.out.println("NotificationService started on port 8083...");
    }
}