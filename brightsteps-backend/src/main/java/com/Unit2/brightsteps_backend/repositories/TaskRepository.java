
package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    // Get all active tasks
    List<Task> findByActiveTrue();

    // Get active tasks for a specific child
    List<Task> findByChild_IdAndActiveTrueOrderBySortOrderAsc(
            Long childId
    );

    // Count active tasks for a child
    long countByChild_IdAndActiveTrue(Long childId);

    // Existing methods
    List<Task> findByChild_IdOrderBySortOrderAsc(
            Long childId
    );

    long countByChild_Id(Long childId);
}
