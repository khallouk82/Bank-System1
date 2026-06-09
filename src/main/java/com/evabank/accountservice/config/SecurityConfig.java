package com.evabank.accountservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration // Marks config class
@EnableMethodSecurity // Enables @PreAuthorize support
public class SecurityConfig { // Security config class



}