package com.Unit2.brightsteps_backend.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyProgress(
        LocalDate startDate,
        LocalDate endDate,
        double weeklyAverage,
        long totalStars,
        List<DailyProgress> dailyProgress
) {
}