
package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.models.Task;
import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")

public class TaskController {

    private final TaskRepository taskRepository;
    private final ChildRepository childRepository;


    // Constructor injection
    public TaskController(TaskRepository taskRepository,ChildRepository childRepository) {
        this.taskRepository = taskRepository;
        this.childRepository = childRepository;
    }

    // 1. GET all tasks
    @GetMapping
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // 2. GET task by ID
    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    // 3. CREATE a new task
    @PostMapping
    public Task createTask(@Valid @RequestBody Task task) {
        return taskRepository.save(task);
    }

    // 4. UPDATE an existing task
    @PutMapping("/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @RequestBody Task updatedTask) {

        return taskRepository.findById(id)
                .map(task -> {
                    task.setPeriod(updatedTask.getPeriod());
                    task.setTime(updatedTask.getTime());
                    task.setTaskName(updatedTask.getTaskName());
                    task.setSortOrder(updatedTask.getSortOrder());

                    return taskRepository.save(task);
                })
                .orElse(null);
    }

    // 5. DELETE a task
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskRepository.deleteById(id);
    }

    @GetMapping("/child/{childId}")
    public ResponseEntity<List<Task>> getTasksByChild(
            @PathVariable Long childId) {

        if (!childRepository.existsById(childId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                taskRepository
                        .findByChild_IdOrderBySortOrderAsc(childId)
        );
    }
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


                    Task savedTask = taskRepository.save(newTask);

                    return ResponseEntity.status(201)
                            .body(savedTask);
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }
}