package com.Unit2.brightsteps_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers(
                                "/api/auth/csrf",
                                "/api/auth/login"
                        ).permitAll()

                        // Logged-in users
                        .requestMatchers(
                                "/api/auth/me",
                                "/api/auth/logout"
                        ).authenticated()

                        // Parent can view their children
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/children/parent/*"
                        ).hasRole("PARENT")

                        // Parent and child can view tasks
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/tasks/child/*"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Parent can create tasks
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/tasks/child/*"
                        ).hasRole("PARENT")

                        // Parent can update tasks
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/tasks/*"
                        ).hasRole("PARENT")

                        // Parent can delete tasks
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/tasks/*"
                        ).hasRole("PARENT")

                        // Parent and child can view completions
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/completions/child/*"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Child can complete tasks
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/completions/*"
                        ).hasRole("CHILD")

                        // Parent and child can view progress
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/progress/child/*/daily",
                                "/api/progress/child/*/weekly"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Block all other endpoints
                        .anyRequest().denyAll()
                )

                .formLogin(form -> form
                        .loginProcessingUrl("/api/auth/login")
                        .usernameParameter("email")
                        .passwordParameter("password")

                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_OK))

                        .failureHandler((request, response, exception) ->
                                response.setStatus(
                                        HttpServletResponse.SC_UNAUTHORIZED))
                )

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")

                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(
                                        HttpServletResponse.SC_NO_CONTENT))
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_UNAUTHORIZED))
                );

        return http.build();
    }
}