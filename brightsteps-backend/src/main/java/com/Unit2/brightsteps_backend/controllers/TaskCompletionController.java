package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.Task;
import com.Unit2.brightsteps_backend.models.TaskCompletion;
import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.TaskCompletionRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/completions")
public class TaskCompletionController {

    private final TaskCompletionRepository completionRepository;
    private final TaskRepository taskRepository;

    public TaskCompletionController(
            TaskCompletionRepository completionRepository,
            TaskRepository taskRepository) {

        this.completionRepository = completionRepository;
        this.taskRepository = taskRepository;
    }

    // GET completion records by date
    @GetMapping
    public List<TaskCompletion> getCompletions(
            @RequestParam LocalDate date) {

        return completionRepository.findByCompletionDate(date);
    }

    // CREATE or UPDATE completion status
    @PreAuthorize("hasRole('CHILD') and " +
            "@ownershipService.canAccessTask(authentication.name, #taskId)")
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskCompletion> updateCompletion(
            @PathVariable Long taskId,
            @RequestParam LocalDate date,
            @RequestBody CompletionRequest request) {

        if (request.completed() == null) {
            return ResponseEntity.badRequest().build();
        }

        Task task = taskRepository.findById(taskId)
                .orElse(null);

        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        TaskCompletion completion = completionRepository
                .findByTask_IdAndCompletionDate(taskId, date)
                .orElseGet(() ->
                        new TaskCompletion(task, date, false));

        completion.setCompleted(request.completed());

        return ResponseEntity.ok(
                completionRepository.save(completion));
    }

    // GET completed task count
    @GetMapping("/count")
    public long getCompletedCount(
            @RequestParam LocalDate date) {

        return completionRepository
                .countByCompletionDateAndCompletedTrue(date);
    }

    public record CompletionRequest(Boolean completed) {
    }
    @PreAuthorize("hasAnyRole('PARENT', 'CHILD') and " +
            "@ownershipService.canAccessChild(authentication.name, #childId)")
    @GetMapping("/child/{childId}")
    public List<TaskCompletion> getChildCompletions(
            @PathVariable Long childId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return completionRepository
                .findByTask_Child_IdAndCompletionDate(
                        childId, date
                );
    }
}