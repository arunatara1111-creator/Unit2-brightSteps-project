package com.Unit2.brightsteps_backend.models;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "task_completions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"task_id", "completion_date"}
        )
)
public class TaskCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Column(name = "completion_date", nullable = false)
    private LocalDate completionDate;

    @Column(nullable = false)
    private boolean completed;

    public TaskCompletion() {
    }

    public TaskCompletion(Task task,
                          LocalDate completionDate,
                          boolean completed) {
        this.task = task;
        this.completionDate = completionDate;
        this.completed = completed;
    }

    public Long getId() {
        return id;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}