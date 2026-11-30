package com.deliciasperuanas.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Únicamente activo con SPRING_PROFILES_ACTIVE=monitoring (laboratorio).
 * El puerto 9091 NO debe publicarse en Render ni en internet.
 */
@Configuration
@Profile("monitoring")
public class MonitoringSecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain monitoringActuatorChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/actuator/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/prometheus", "/actuator/health").permitAll()
                .anyRequest().denyAll())
            .build();
    }
}
