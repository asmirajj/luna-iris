package com.myGirlsApp.girlsApp.controller;

import com.myGirlsApp.girlsApp.service.MenstrualCycleService;
import com.myGirlsApp.girlsApp.service.JournalEntryService;
import com.myGirlsApp.girlsApp.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final MenstrualCycleService menstrualCycleService;
    private final JournalEntryService journalEntryService;
    private final AssignmentService assignmentService;

    @Autowired
    public AnalyticsController(MenstrualCycleService menstrualCycleService, JournalEntryService journalEntryService, AssignmentService assignmentService) {
        this.menstrualCycleService = menstrualCycleService;
        this.journalEntryService = journalEntryService;
        this.assignmentService = assignmentService;
    }

    // GET /api/analytics/cycle/length-history?userId=1
    @GetMapping("/cycle/length-history")
    public List<Map<String, Object>> getCycleLengthHistory(@RequestParam Long userId) {
        return menstrualCycleService.getCycleLengthHistory(userId);
    }

    // GET /api/analytics/cycle/symptom-frequency?userId=1
    @GetMapping("/cycle/symptom-frequency")
    public Map<String, Integer> getSymptomFrequency(@RequestParam Long userId) {
        return menstrualCycleService.getSymptomFrequency(userId);
    }

    // GET /api/analytics/cycle/regularity?userId=1
    @GetMapping("/cycle/regularity")
    public Double getCycleRegularity(@RequestParam Long userId) {
        return menstrualCycleService.getCycleRegularity(userId);
    }

    // Mood Analytics
    @GetMapping("/mood/trends")
    public Map<java.time.LocalDate, Map<String, Long>> getMoodTrendsByDay(@RequestParam Long userId) {
        return journalEntryService.getMoodTrendsByDay(userId);
    }

    @GetMapping("/mood/frequency")
    public Map<String, Long> getMoodFrequency(@RequestParam Long userId) {
        return journalEntryService.getMoodFrequency(userId);
    }

    // Academic Analytics
    @GetMapping("/academics/completion-rate")
    public double getCompletionRate(@RequestParam Long userId) {
        return assignmentService.getCompletionRate(userId);
    }

    @GetMapping("/academics/deadlines-met-missed")
    public Map<String, Long> getDeadlinesMetMissed(@RequestParam Long userId) {
        return assignmentService.getDeadlinesMetMissed(userId);
    }

    @GetMapping("/academics/study-streak")
    public long getLongestStudyStreak(@RequestParam Long userId) {
        return assignmentService.getLongestStudyStreak(userId);
    }

    // Cross-Module Analytics: Mood vs. Cycle Phase (simple version)
    @GetMapping("/cross/mood-vs-cycle-phase")
    public Map<String, Long> getMoodVsCyclePhase(@RequestParam Long userId) {
        var cycles = menstrualCycleService.getCyclesByUserId(userId);
        var entries = journalEntryService.getAllJournalEntries().stream()
            .filter(e -> e.getUser() != null && e.getUser().getId().equals(userId))
            .toList();
        Map<String, Long> result = new HashMap<>();
        for (var entry : entries) {
            var date = entry.getTimestamp().toLocalDate();
            String phase = "other";
            for (var cycle : cycles) {
                if (cycle.getStartDate() != null && cycle.getEndDate() != null) {
                    if (!date.isBefore(cycle.getStartDate()) && !date.isAfter(cycle.getEndDate())) {
                        phase = "period";
                        break;
                    } else if (cycle.getStartDate() != null && date.isAfter(cycle.getStartDate().minusDays(5)) && date.isBefore(cycle.getStartDate())) {
                        phase = "pre-period";
                    }
                }
            }
            String key = entry.getMood() + "-" + phase;
            result.put(key, result.getOrDefault(key, 0L) + 1);
        }
        return result;
    }

    // User Engagement Analytics
    @GetMapping("/journal/entry-frequency")
    public Map<java.time.LocalDate, Long> getEntryFrequencyByDay(@RequestParam Long userId) {
        return journalEntryService.getEntryFrequencyByDay(userId);
    }

    @GetMapping("/journal/active-days")
    public long getActiveDaysCount(@RequestParam Long userId) {
        return journalEntryService.getActiveDaysCount(userId);
    }

    @GetMapping("/user/feature-usage")
    public Map<String, Long> getFeatureUsage(@RequestParam Long userId) {
        long cycles = menstrualCycleService.getCyclesByUserId(userId).size();
        long assignments = assignmentService.getAllAssignments().stream().filter(a -> a.getUser() != null && a.getUser().getId().equals(userId)).count();
        long journals = journalEntryService.getAllJournalEntries().stream().filter(e -> e.getUser() != null && e.getUser().getId().equals(userId)).count();
        Map<String, Long> usage = new HashMap<>();
        usage.put("menstrualCycles", cycles);
        usage.put("assignments", assignments);
        usage.put("journalEntries", journals);
        return usage;
    }

    // Cross-Module Analytics: Academic performance vs. mood
    @GetMapping("/cross/academic-performance-vs-mood")
    public Map<String, Double> getAcademicPerformanceVsMood(@RequestParam Long userId) {
        var assignments = assignmentService.getAllAssignments().stream()
            .filter(a -> a.getUser() != null && a.getUser().getId().equals(userId) && "completed".equalsIgnoreCase(a.getStatus()) && a.getDeadline() != null)
            .toList();
        var entries = journalEntryService.getAllJournalEntries().stream()
            .filter(e -> e.getUser() != null && e.getUser().getId().equals(userId))
            .toList();
        Map<java.time.LocalDate, java.util.List<String>> moodsByDay = new HashMap<>();
        for (var entry : entries) {
            var date = entry.getTimestamp().toLocalDate();
            moodsByDay.computeIfAbsent(date, d -> new java.util.ArrayList<>()).add(entry.getMood());
        }
        Map<String, Integer> moodScore = Map.of("happy", 2, "neutral", 1, "sad", 0); // Example scoring
        Map<String, Double> result = new HashMap<>();
        for (var assignment : assignments) {
            var date = assignment.getDeadline();
            var moods = moodsByDay.get(date);
            if (moods != null && !moods.isEmpty()) {
                double avg = moods.stream().mapToInt(m -> moodScore.getOrDefault(m.toLowerCase(), 1)).average().orElse(1);
                result.put(date.toString(), avg);
            }
        }
        return result;
    }
}
