package com.Unit2.brightsteps_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.Customizer;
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
                // Enable CORS for React frontend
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

                        // CHILD PROFILE PERMISSIONS

                        // Parent can view and count their children
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/children/parent/*",
                                "/api/children/parent/*/count"
                        ).hasRole("PARENT")

                        // Parent and child can view authorized profiles
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/children/*"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Parent can create child profiles
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/children/parent/*"
                        ).hasRole("PARENT")

                        // Parent can update child profiles
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/children/*"
                        ).hasRole("PARENT")

                        // Disable child deletion for now
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/children/*"
                        ).denyAll()

                        // TASK PERMISSIONS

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

                        // TASK COMPLETION PERMISSIONS
                        // Parent and child can view completions
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/completions/child/*"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Only child can complete tasks
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/completions/*"
                        ).hasRole("CHILD")

                        // PROGRESS PERMISSIONS

                        // Parent and child can view progress
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/progress/child/*/daily",
                                "/api/progress/child/*/weekly"
                        ).hasAnyRole("PARENT", "CHILD")

                        // Block all other endpoints
                        .anyRequest().denyAll()
                )
                // CSRF protection
                // LOGIN CONFIGURATION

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

                // LOGOUT CONFIGURATION

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")

                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(
                                        HttpServletResponse.SC_NO_CONTENT))
                )

                // EXCEPTION HANDLING

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_UNAUTHORIZED))
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_FORBIDDEN))

                );

        return http.build();
    }
}