package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.Child;
import com.Unit2.brightsteps_backend.models.Parent;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;
import com.Unit2.brightsteps_backend.repositories.ParentRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/children")
public class ChildController {

    private final ChildRepository childRepository;
    private final ParentRepository parentRepository;

    public ChildController(
            ChildRepository childRepository,
            ParentRepository parentRepository) {

        this.childRepository = childRepository;
        this.parentRepository = parentRepository;
    }

    // Get all children
    @GetMapping
    public List<Child> getAllChildren() {
        return childRepository.findAll();
    }

    // Get child by ID
    @PreAuthorize("hasAnyRole('PARENT', 'CHILD') and " +
            "@ownershipService.canAccessChild(authentication.name, #id)")
    @GetMapping("/{id}")
    public ResponseEntity<Child> getChild(
            @PathVariable Long id) {

        return childRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // Get all children belonging to a parent
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.isParentOwner(authentication.name, #parentId)")
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<Child>> getChildrenByParent(
            @PathVariable Long parentId) {

        if (!parentRepository.existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                childRepository.findByParent_Id(parentId)
        );
    }

    // Create a child for a parent
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.isParentOwner(authentication.name, #parentId)")
    @PostMapping("/parent/{parentId}")
    public ResponseEntity<Child> createChild(
            @PathVariable Long parentId,
            @Valid @RequestBody Child child) {

        Parent parent = parentRepository
                .findById(parentId)
                .orElse(null);

        if (parent == null) {
            return ResponseEntity.notFound().build();
        }

        Child newChild = new Child(
                child.getName(),
                child.getAge(),
                parent
        );

        return ResponseEntity.status(201)
                .body(childRepository.save(newChild));
    }

    // Update child
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.canAccessChild(authentication.name, #id)")
    @PutMapping("/{id}")
    public ResponseEntity<Child> updateChild(
            @PathVariable Long id,
            @Valid @RequestBody Child child) {

        Child existingChild = childRepository
                .findById(id)
                .orElse(null);

        if (existingChild == null) {
            return ResponseEntity.notFound().build();
        }

        existingChild.setName(child.getName());
        existingChild.setAge(child.getAge());

        return ResponseEntity.ok(
                childRepository.save(existingChild)
        );
    }

    // Delete child
    @PreAuthorize("denyAll()")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChild(
            @PathVariable Long id) {

        if (!childRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        childRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // Count children belonging to a parent
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.isParentOwner(authentication.name, #parentId)")
    @GetMapping("/parent/{parentId}/count")
    public ResponseEntity<Long> countChildren(
            @PathVariable Long parentId) {

        if (!parentRepository.existsById(parentId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                childRepository.countByParent_Id(parentId)
        );
    }
}