package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.UserAccount;
import com.Unit2.brightsteps_backend.repositories.UserAccountRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccountRepository userAccountRepository;

    public AuthController(
            UserAccountRepository userAccountRepository) {

        this.userAccountRepository = userAccountRepository;
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            Authentication authentication) {

        UserAccount account = userAccountRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        return Map.of(
                "id", account.getId(),
                "email", account.getEmail(),
                "role", account.getRole().name(),
                "profileId", account.getProfileId()
        );
    }
}