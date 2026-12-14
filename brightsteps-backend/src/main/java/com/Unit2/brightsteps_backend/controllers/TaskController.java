
package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.Task;
import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final ChildRepository childRepository;

    public TaskController(
            TaskRepository taskRepository,
            ChildRepository childRepository) {

        this.taskRepository = taskRepository;
        this.childRepository = childRepository;
    }

    // GET tasks assigned to a specific child
    @PreAuthorize("hasAnyRole('PARENT', 'CHILD') and " +
            "@ownershipService.canAccessChild(authentication.name, #childId)")
    @GetMapping("/child/{childId}")
    public ResponseEntity<List<Task>> getTasksByChild(
            @PathVariable Long childId) {

        if (!childRepository.existsById(childId)) {
            return ResponseEntity.notFound().build();
        }

        List<Task> tasks = taskRepository
                .findByChild_IdAndActiveTrueOrderBySortOrderAsc(childId);

        return ResponseEntity.ok(tasks);
    }

    // POST - Parent creates a task for their child
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.canAccessChild(authentication.name, #childId)")
    @PostMapping("/child/{childId}")
    public ResponseEntity<Task> createTaskForChild(
            @PathVariable Long childId,
            @Valid @RequestBody Task task) {

        return childRepository.findById(childId)
                .map(child -> {

                    Task newTask = new Task(
                            task.getPeriod(),
                            task.getTime(),
                            task.getTaskName(),
                            task.getSortOrder()
                    );

                    newTask.setChild(child);
                    newTask.setActive(true);

                    Task savedTask = taskRepository.save(newTask);

                    return ResponseEntity
                            .status(201)
                            .body(savedTask);

                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // PUT - Parent updates their child's task
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.canAccessTask(authentication.name, #id)")
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody Task updatedTask) {

        return taskRepository.findById(id)
                .filter(Task::isActive)
                .map(existingTask -> {

                    existingTask.setPeriod(
                            updatedTask.getPeriod());

                    existingTask.setTime(
                            updatedTask.getTime());

                    existingTask.setTaskName(
                            updatedTask.getTaskName());

                    existingTask.setSortOrder(
                            updatedTask.getSortOrder());

                    Task savedTask =
                            taskRepository.save(existingTask);

                    return ResponseEntity.ok(savedTask);

                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // DELETE - Parent soft deletes their child's task
    @PreAuthorize("hasRole('PARENT') and " +
            "@ownershipService.canAccessTask(authentication.name, #id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        Task task = taskRepository.findById(id)
                .orElse(null);

        if (task == null || !task.isActive()) {
            return ResponseEntity.notFound().build();
        }

        task.setActive(false);

        taskRepository.save(task);

        return ResponseEntity.noContent().build();
    }
}
