package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.TaskCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskCompletionRepository
        extends JpaRepository<TaskCompletion, Long> {

    // Get completions for a particular date
    List<TaskCompletion> findByCompletionDate(
            LocalDate completionDate);

    // Find a specific task completion
    Optional<TaskCompletion> findByTask_IdAndCompletionDate(
            Long taskId, LocalDate completionDate);

    // Count all completed tasks for a date
    long countByCompletionDateAndCompletedTrue(
            LocalDate completionDate);

    // Get completions for a specific child
    List<TaskCompletion> findByTask_Child_IdAndCompletionDate(
            Long childId,
            LocalDate completionDate
    );

    long countByTask_Child_IdAndCompletionDateAndCompletedTrue(
            Long childId,
            LocalDate completionDate
    );
    long countByTask_Child_IdAndTask_ActiveTrueAndCompletionDateAndCompletedTrue(
            Long childId,
            LocalDate completionDate
    );
}