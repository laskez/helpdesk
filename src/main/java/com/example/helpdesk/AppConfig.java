package com.example.helpdesk;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {
    // Для тестов
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}