package com.Unit2.brightsteps_backend.dto;

import java.time.LocalDate;

public record DailyProgress(
        LocalDate date,
        long totalTasks,
        long completedTasks,
        long remainingTasks,
        double percentage,
        long starsEarned
) {
}