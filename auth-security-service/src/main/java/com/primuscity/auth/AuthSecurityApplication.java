package com.primuscity.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthSecurityApplication {
    public static void main(String[] args) {
        System.setProperty("spring.threads.virtual.enabled", "true"); // Java 23 Loom Virtual Threads Enabled
        SpringApplication.run(AuthSecurityApplication.class, args);
    }
}
