package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.dto.DailyProgress;
import com.Unit2.brightsteps_backend.dto.WeeklyProgress;
import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.TaskCompletionRepository;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "http://localhost:5173")
public class ProgressController {

    private final TaskRepository taskRepository;
    private final TaskCompletionRepository completionRepository;

    public ProgressController(
            TaskRepository taskRepository,
            TaskCompletionRepository completionRepository) {

        this.taskRepository = taskRepository;
        this.completionRepository = completionRepository;
    }

    // Get daily progress
    @GetMapping("/daily")
    public DailyProgress getDailyProgress(
            @RequestParam LocalDate date) {

        long totalTasks = taskRepository.count();

        long completedTasks = completionRepository
                .countByCompletionDateAndCompletedTrue(date);

        long remainingTasks = totalTasks - completedTasks;

        double percentage = totalTasks == 0
                ? 0
                : (completedTasks * 100.0) / totalTasks;

        percentage = Math.round(percentage * 100.0) / 100.0;

        long starsEarned = completedTasks;

        return new DailyProgress(
                date,
                totalTasks,
                completedTasks,
                remainingTasks,
                percentage,
                starsEarned
        );
    }

    // Get progress for the last seven days
    @GetMapping("/weekly")
    public WeeklyProgress getWeeklyProgress(
            @RequestParam LocalDate date) {

        LocalDate startDate = date.minusDays(6);

        List<DailyProgress> dailyProgress = new ArrayList<>();

        double totalPercentage = 0;
        long totalStars = 0;

        for (int i = 0; i < 7; i++) {

            LocalDate currentDate = startDate.plusDays(i);

            DailyProgress progress =
                    getDailyProgress(currentDate);

            dailyProgress.add(progress);

            totalPercentage += progress.percentage();

            totalStars += progress.starsEarned();
        }

        double weeklyAverage = totalPercentage / 7;

        weeklyAverage =
                Math.round(weeklyAverage * 100.0) / 100.0;

        return new WeeklyProgress(
                startDate,
                date,
                weeklyAverage,
                totalStars,
                dailyProgress
        );
    }
}