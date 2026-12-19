package com.codigo.soporte.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FechaConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
