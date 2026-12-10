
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
    public TaskController(
            TaskRepository taskRepository,
            ChildRepository childRepository) {

        this.taskRepository = taskRepository;
        this.childRepository = childRepository;
    }

    // 1. GET all active tasks
    @GetMapping
    public List<Task> getAllTasks() {

        return taskRepository.findByActiveTrue();
    }

    // 2. GET active task by ID
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable Long id) {

        return taskRepository.findById(id)
                .filter(Task::isActive)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // 3. CREATE a new task
    @PostMapping
    public ResponseEntity<Task> createTask(
            @Valid @RequestBody Task task) {

        task.setActive(true);

        Task savedTask = taskRepository.save(task);

        return ResponseEntity.status(201)
                .body(savedTask);
    }

    // 4. UPDATE an existing active task
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody Task updatedTask) {

        return taskRepository.findById(id)
                .filter(Task::isActive)
                .map(task -> {

                    task.setPeriod(updatedTask.getPeriod());
                    task.setTime(updatedTask.getTime());
                    task.setTaskName(updatedTask.getTaskName());
                    task.setSortOrder(updatedTask.getSortOrder());

                    Task savedTask = taskRepository.save(task);

                    return ResponseEntity.ok(savedTask);
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // 5. SOFT DELETE a task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        Task task = taskRepository.findById(id)
                .orElse(null);

        if (task == null || !task.isActive()) {
            return ResponseEntity.notFound().build();
        }

        // Do not permanently delete the task
        task.setActive(false);

        taskRepository.save(task);

        return ResponseEntity.noContent().build();
    }

    // 6. GET active tasks assigned to a child
    @GetMapping("/child/{childId}")
    public ResponseEntity<List<Task>> getTasksByChild(
            @PathVariable Long childId) {

        if (!childRepository.existsById(childId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                taskRepository
                        .findByChild_IdAndActiveTrueOrderBySortOrderAsc(
                                childId
                        )
        );
    }

    // 7. CREATE a task for a specific child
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

                    Task savedTask =
                            taskRepository.save(newTask);

                    return ResponseEntity.status(201)
                            .body(savedTask);
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }
}
