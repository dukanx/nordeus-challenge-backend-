package com.nordeus.challenge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.nordeus.challenge")
public class NordeusChallengeApplication {
    public static void main(String[] args) {
        SpringApplication.run(NordeusChallengeApplication.class, args);
    }
}
