package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.TaskCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskCompletionRepository
        extends JpaRepository<TaskCompletion, Long> {

    List<TaskCompletion> findByCompletionDate(
            LocalDate completionDate);

    Optional<TaskCompletion> findByTask_IdAndCompletionDate(
            Long taskId, LocalDate completionDate);

    long countByCompletionDateAndCompletedTrue(
            LocalDate completionDate);
}