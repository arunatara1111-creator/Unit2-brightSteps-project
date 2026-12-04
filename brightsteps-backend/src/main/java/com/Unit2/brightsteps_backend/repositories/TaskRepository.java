package com.Unit2.brightsteps_backend.repositories;

import com.Unit2.brightsteps_backend.models.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
