package com.example.otp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Spring Boot OTP Authentication Service application.
 * Automatically scans components under the base package 'com.example.otp'.
 */
@SpringBootApplication
public class OtpApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtpApiApplication.class, args);
    }
}
