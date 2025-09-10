package com.myGirlsApp.girlsApp.service;

import com.myGirlsApp.girlsApp.model.MenstrualCycle;
import com.myGirlsApp.girlsApp.repository.MenstrualCycleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Collections;

@Service
public class MenstrualCycleService {
    private final MenstrualCycleRepository menstrualCycleRepository;

    @Autowired
    public MenstrualCycleService(MenstrualCycleRepository menstrualCycleRepository) {
        this.menstrualCycleRepository = menstrualCycleRepository;
    }

    public MenstrualCycle createCycle(MenstrualCycle cycle) {
        return menstrualCycleRepository.save(cycle);
    }

    public Optional<MenstrualCycle> getCycle(Long id) {
        return menstrualCycleRepository.findById(id);
    }

    public List<MenstrualCycle> getAllCycles() {
        return menstrualCycleRepository.findAll();
    }

    public MenstrualCycle updateCycle(Long id, MenstrualCycle updatedCycle) {
        return menstrualCycleRepository.findById(id)
                .map(cycle -> {
                    cycle.setStartDate(updatedCycle.getStartDate());
                    cycle.setEndDate(updatedCycle.getEndDate());
                    cycle.setSymptoms(updatedCycle.getSymptoms());
                    return menstrualCycleRepository.save(cycle);
                })
                .orElse(null);
    }

    public void deleteCycle(Long id) {
        menstrualCycleRepository.deleteById(id);
    }

    // Store a new cycle
    public MenstrualCycle saveCycle(MenstrualCycle cycle) {
        return menstrualCycleRepository.save(cycle);
    }

    // Get all cycles for a user (cycle history)
    public List<MenstrualCycle> getCyclesByUserId(Long userId) {
        return menstrualCycleRepository.findByUserIdOrderByStartDateDesc(userId);
    }

    // Predict next cycle start date (simple average of last 3 cycles)
    public LocalDate predictNextCycleStart(Long userId) {
        List<MenstrualCycle> cycles = getCyclesByUserId(userId);
        if (cycles.size() < 2) return null;
        long totalLength = 0;
        int count = 0;
        for (int i = 0; i < cycles.size() - 1 && count < 3; i++, count++) {
            MenstrualCycle current = cycles.get(i);
            MenstrualCycle next = cycles.get(i + 1);
            totalLength += ChronoUnit.DAYS.between(next.getStartDate(), current.getStartDate());
        }
        if (count == 0) return null;
        long avgLength = totalLength / count;
        return cycles.get(0).getStartDate().plusDays(avgLength);
    }

    // Example: Provide a simple health insight (e.g., average cycle length)
    public Long getAverageCycleLength(Long userId) {
        List<MenstrualCycle> cycles = getCyclesByUserId(userId);
        if (cycles.size() < 2) return null;
        long totalLength = 0;
        int count = 0;
        for (int i = 0; i < cycles.size() - 1; i++, count++) {
            MenstrualCycle current = cycles.get(i);
            MenstrualCycle next = cycles.get(i + 1);
            totalLength += ChronoUnit.DAYS.between(next.getStartDate(), current.getStartDate());
        }
        if (count == 0) return null;
        return totalLength / count;
    }

    // Get cycle length history (for trend charts)
    public List<Map<String, Object>> getCycleLengthHistory(Long userId) {
        List<MenstrualCycle> cycles = getCyclesByUserId(userId);
        List<Map<String, Object>> history = new ArrayList<>();
        for (int i = 0; i < cycles.size() - 1; i++) {
            MenstrualCycle current = cycles.get(i);
            MenstrualCycle next = cycles.get(i + 1);
            long length = ChronoUnit.DAYS.between(next.getStartDate(), current.getStartDate());
            Map<String, Object> entry = new HashMap<>();
            entry.put("startDate", current.getStartDate());
            entry.put("length", length);
            history.add(entry);
        }
        Collections.reverse(history); // oldest first
        return history;
    }

    // Get symptom frequency (for bar/pie charts)
    public Map<String, Integer> getSymptomFrequency(Long userId) {
        List<MenstrualCycle> cycles = getCyclesByUserId(userId);
        Map<String, Integer> freq = new HashMap<>();
        for (MenstrualCycle cycle : cycles) {
            if (cycle.getSymptoms() != null && !cycle.getSymptoms().isEmpty()) {
                String[] symptomsArr = cycle.getSymptoms().split(",");
                for (String s : symptomsArr) {
                    String symptom = s.trim().toLowerCase();
                    if (!symptom.isEmpty()) {
                        freq.put(symptom, freq.getOrDefault(symptom, 0) + 1);
                    }
                }
            }
        }
        return freq;
    }

    // Get period regularity (standard deviation of cycle lengths)
    public Double getCycleRegularity(Long userId) {
        List<MenstrualCycle> cycles = getCyclesByUserId(userId);
        List<Long> lengths = new ArrayList<>();
        for (int i = 0; i < cycles.size() - 1; i++) {
            MenstrualCycle current = cycles.get(i);
            MenstrualCycle next = cycles.get(i + 1);
            long length = ChronoUnit.DAYS.between(next.getStartDate(), current.getStartDate());
            lengths.add(length);
        }
        if (lengths.size() < 2) return null;
        double avg = lengths.stream().mapToLong(l -> l).average().orElse(0);
        double variance = lengths.stream().mapToDouble(l -> Math.pow(l - avg, 2)).sum() / (lengths.size() - 1);
        return Math.sqrt(variance);
    }

    // TODO: Implement reminders/notifications logic as needed
}
