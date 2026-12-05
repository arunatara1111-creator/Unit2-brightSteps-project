package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.Child;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChildRepository
        extends JpaRepository<Child, Long> {

    List<Child> findByParent_Id(Long parentId);

    boolean existsByParent_Id(Long parentId);

    long countByParent_Id(Long parentId);
}