package com.example.parkinglot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/parking/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/parking/v1/user/**").hasAnyRole("USER","ADMIN")
                .anyRequest().authenticated()
        );

        if ("prod".equals(activeProfile)) {
            // PROD: only OAuth2 login
            http.oauth2Login();
            http.httpBasic().disable();
        } else {
            // DEV: allow both Basic Auth and OAuth2
            http.httpBasic();
            http.oauth2Login();
        }

        http.csrf(csrf -> csrf.disable());
        return http.build();
    }

    // In-memory users only for dev profile
    @Bean
    @Profile("dev")
    public UserDetailsService users() {
        UserDetails user = User.withUsername("user")
                .password("{noop}password")
                .roles("USER")
                .build();
        UserDetails admin = User.withUsername("admin")
                .password("{noop}password")
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }
}