package com.Unit2.brightsteps_backend.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Period is required")
    private String period;

    @NotBlank(message = "Time is required")
    private String time;

    @NotBlank(message = "Task name is required")
    private String taskName;
    private Integer sortOrder;

    public Task() {
    }
    public Task(String period, String time, String taskName, Integer sortOrder) {
        this.period = period;
        this.time = time;
        this.taskName = taskName;
        this.sortOrder = sortOrder;
    }

    public Long getId() {
        return id;
    }


    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
