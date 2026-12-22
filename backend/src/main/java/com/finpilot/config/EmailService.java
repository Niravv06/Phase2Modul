package com.finpilot.config;

public interface EmailService {
    void send(String to, String subject, String body);
}
