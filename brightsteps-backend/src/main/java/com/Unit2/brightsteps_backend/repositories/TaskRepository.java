package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByChild_IdOrderBySortOrderAsc(
            Long childId
    );
    long countByChild_Id(Long childId);
}
