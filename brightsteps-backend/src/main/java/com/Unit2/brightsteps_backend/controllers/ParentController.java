package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.Parent;
import com.Unit2.brightsteps_backend.repositories.ParentRepository;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parents")
public class ParentController {

    private final ParentRepository parentRepository;
    private final ChildRepository childRepository;

    public ParentController(
            ParentRepository parentRepository,
            ChildRepository childRepository) {

        this.parentRepository = parentRepository;
        this.childRepository = childRepository;
    }

    // Get all parents
    @GetMapping
    public List<Parent> getAllParents() {
        return parentRepository.findAll();
    }

    // Get parent by ID
    @GetMapping("/{id}")
    public ResponseEntity<Parent> getParent(
            @PathVariable Long id) {

        return parentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // Create parent
    @PostMapping
    public ResponseEntity<Parent> createParent(
            @Valid @RequestBody Parent parent) {

        if (parentRepository.existsByEmail(parent.getEmail())) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.status(201)
                .body(parentRepository.save(parent));
    }

    // Update parent
    @PutMapping("/{id}")
    public ResponseEntity<Parent> updateParent(
            @PathVariable Long id,
            @Valid @RequestBody Parent parent) {

        Parent existingParent =
                parentRepository.findById(id).orElse(null);

        if (existingParent == null) {
            return ResponseEntity.notFound().build();
        }

        if (!existingParent.getEmail().equals(parent.getEmail())
                && parentRepository.existsByEmail(parent.getEmail())) {

            return ResponseEntity.status(409).build();
        }

        existingParent.setName(parent.getName());
        existingParent.setEmail(parent.getEmail());

        return ResponseEntity.ok(
                parentRepository.save(existingParent));
    }

    // Delete parent
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParent(
            @PathVariable Long id) {

        if (!parentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        if (childRepository.existsByParent_Id(id)) {
            return ResponseEntity.status(409).build();
        }

        parentRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}