
package com.Unit2.brightsteps_backend.config;

import com.Unit2.brightsteps_backend.models.Role;
import com.Unit2.brightsteps_backend.models.UserAccount;

import com.Unit2.brightsteps_backend.repositories.UserAccountRepository;
import com.Unit2.brightsteps_backend.repositories.ParentRepository;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class AccountSetup implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final ParentRepository parentRepository;
    private final ChildRepository childRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${DEMO_PARENT_PASSWORD}")
    private String parentPassword;

    @Value("${DEMO_LIAM_PASSWORD}")
    private String liamPassword;

    @Value("${DEMO_SAM_PASSWORD}")
    private String samPassword;

    public AccountSetup(
            UserAccountRepository userAccountRepository,
            ParentRepository parentRepository,
            ChildRepository childRepository,
            PasswordEncoder passwordEncoder) {

        this.userAccountRepository = userAccountRepository;
        this.parentRepository = parentRepository;
        this.childRepository = childRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        createAccount(
                "parent@brightsteps.test",
                parentPassword,
                Role.PARENT,
                1L
        );

        createAccount(
                "liam@brightsteps.test",
                liamPassword,
                Role.CHILD,
                1L
        );

        createAccount(
                "sam@brightsteps.test",
                samPassword,
                Role.CHILD,
                2L
        );
    }

    private void createAccount(
            String email,
            String password,
            Role role,
            Long profileId) {

        if (userAccountRepository.existsByEmail(email)) {
            return;
        }

        boolean profileExists = role == Role.PARENT
                ? parentRepository.existsById(profileId)
                : childRepository.existsById(profileId);

        if (!profileExists) {
            throw new IllegalStateException(
                    "Profile not found: " + role + " " + profileId
            );
        }

        UserAccount account = new UserAccount(
                email,
                passwordEncoder.encode(password),
                role,
                profileId
        );

        userAccountRepository.save(account);

        System.out.println("Demo account created: " + email);
    }
}
