package com.Unit2.brightsteps_backend.controllers;

import com.Unit2.brightsteps_backend.dto.DailyProgress;
import com.Unit2.brightsteps_backend.dto.WeeklyProgress;

import com.Unit2.brightsteps_backend.repositories.TaskRepository;
import com.Unit2.brightsteps_backend.repositories.TaskCompletionRepository;
import com.Unit2.brightsteps_backend.repositories.ChildRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final TaskRepository taskRepository;
    private final TaskCompletionRepository completionRepository;
    private final ChildRepository childRepository;

    // Constructor injection
    public ProgressController(
            TaskRepository taskRepository,
            TaskCompletionRepository completionRepository,
            ChildRepository childRepository) {

        this.taskRepository = taskRepository;
        this.completionRepository = completionRepository;
        this.childRepository = childRepository;
    }

    // 1. Daily progress for a child
    @PreAuthorize("hasAnyRole('PARENT', 'CHILD') and " +
            "@ownershipService.canAccessChild(authentication.name, #childId)")
    @GetMapping("/child/{childId}/daily")
    public ResponseEntity<DailyProgress> getDailyProgress(
            @PathVariable Long childId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        if (!childRepository.existsById(childId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                calculateDailyProgress(childId, date)
        );
    }

    // 2. Weekly progress for a child
    @PreAuthorize("hasAnyRole('PARENT', 'CHILD') and " +
            "@ownershipService.canAccessChild(authentication.name, #childId)")
    @GetMapping("/child/{childId}/weekly")
    public ResponseEntity<WeeklyProgress> getWeeklyProgress(
            @PathVariable Long childId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        if (!childRepository.existsById(childId)) {
            return ResponseEntity.notFound().build();
        }

        List<DailyProgress> days = new ArrayList<>();

        double totalPercentage = 0;
        long totalStars = 0;

        for (int i = 6; i >= 0; i--) {

            LocalDate currentDate = date.minusDays(i);

            DailyProgress progress =
                    calculateDailyProgress(
                            childId, currentDate
                    );

            days.add(progress);

            totalPercentage += progress.percentage();

            totalStars += progress.starsEarned();
        }

        double weeklyAverage =
                Math.round(
                        (totalPercentage / 7) * 100
                ) / 100.0;

        WeeklyProgress weeklyProgress =
                new WeeklyProgress(
                        date.minusDays(6),
                        date,
                        weeklyAverage,
                        totalStars,
                        days
                );

        return ResponseEntity.ok(weeklyProgress);
    }

    // 3. Reusable daily progress calculation
    private DailyProgress calculateDailyProgress(
            Long childId,
            LocalDate date) {

        long totalTasks =
                taskRepository.countByChild_IdAndActiveTrue(childId);

        long completedTasks =
                completionRepository
                        .countByTask_Child_IdAndTask_ActiveTrueAndCompletionDateAndCompletedTrue(
                                childId, date
                        );

        long remainingTasks =
                totalTasks - completedTasks;

        double percentage = totalTasks == 0
                ? 0
                : (completedTasks * 100.0) / totalTasks;

        percentage =
                Math.round(percentage * 100) / 100.0;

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
}