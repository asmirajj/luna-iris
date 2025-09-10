package com.myGirlsApp.girlsApp.service;

import com.myGirlsApp.girlsApp.model.Assignment;
import com.myGirlsApp.girlsApp.repository.AssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;

    @Autowired
    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    public Assignment createAssignment(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    public Optional<Assignment> getAssignment(Long id) {
        return assignmentRepository.findById(id);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Assignment updateAssignment(Long id, Assignment updatedAssignment) {
        return assignmentRepository.findById(id)
                .map(assignment -> {
                    assignment.setTitle(updatedAssignment.getTitle());
                    assignment.setDescription(updatedAssignment.getDescription());
                    assignment.setDeadline(updatedAssignment.getDeadline());
                    assignment.setStatus(updatedAssignment.getStatus());
                    return assignmentRepository.save(assignment);
                })
                .orElse(null);
    }

    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }

    // Assignment completion rate
    public double getCompletionRate(Long userId) {
        List<Assignment> assignments = assignmentRepository.findAll().stream()
            .filter(a -> a.getUser() != null && a.getUser().getId().equals(userId))
            .collect(Collectors.toList());
        if (assignments.isEmpty()) return 0.0;
        long completed = assignments.stream().filter(a -> "completed".equalsIgnoreCase(a.getStatus())).count();
        return (double) completed / assignments.size();
    }

    // Deadlines met/missed
    public Map<String, Long> getDeadlinesMetMissed(Long userId) {
        List<Assignment> assignments = assignmentRepository.findAll().stream()
            .filter(a -> a.getUser() != null && a.getUser().getId().equals(userId))
            .collect(Collectors.toList());
        long met = assignments.stream().filter(a -> "completed".equalsIgnoreCase(a.getStatus()) && a.getDeadline() != null && a.getDeadline().isAfter(LocalDate.now().minusDays(1))).count();
        long missed = assignments.stream().filter(a -> "completed".equalsIgnoreCase(a.getStatus()) && a.getDeadline() != null && a.getDeadline().isBefore(LocalDate.now())).count();
        Map<String, Long> result = new HashMap<>();
        result.put("met", met);
        result.put("missed", missed);
        return result;
    }

    // Study streaks (longest streak of days with at least one completed assignment)
    public long getLongestStudyStreak(Long userId) {
        List<Assignment> assignments = assignmentRepository.findAll().stream()
            .filter(a -> a.getUser() != null && a.getUser().getId().equals(userId) && "completed".equalsIgnoreCase(a.getStatus()) && a.getDeadline() != null)
            .collect(Collectors.toList());
        Map<LocalDate, Long> completedByDay = assignments.stream()
            .collect(Collectors.groupingBy(Assignment::getDeadline, Collectors.counting()));
        if (completedByDay.isEmpty()) return 0;
        // Find longest streak
        long maxStreak = 1, currentStreak = 1;
        LocalDate prev = null;
        for (LocalDate date : completedByDay.keySet().stream().sorted().collect(Collectors.toList())) {
            if (prev != null && date.minusDays(1).equals(prev)) {
                currentStreak++;
            } else {
                currentStreak = 1;
            }
            if (currentStreak > maxStreak) maxStreak = currentStreak;
            prev = date;
        }
        return maxStreak;
    }
}
