package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.Parent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentRepository
        extends JpaRepository<Parent, Long> {

    boolean existsByEmail(String email);
}