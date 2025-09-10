package com.myGirlsApp.girlsApp.service;

import com.myGirlsApp.girlsApp.model.JournalEntry;
import com.myGirlsApp.girlsApp.repository.JournalEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JournalEntryService {
    private final JournalEntryRepository journalEntryRepository;

    @Autowired
    public JournalEntryService(JournalEntryRepository journalEntryRepository) {
        this.journalEntryRepository = journalEntryRepository;
    }

    public JournalEntry createJournalEntry(JournalEntry entry) {
        return journalEntryRepository.save(entry);
    }

    public Optional<JournalEntry> getJournalEntry(Long id) {
        return journalEntryRepository.findById(id);
    }

    public List<JournalEntry> getAllJournalEntries() {
        return journalEntryRepository.findAll();
    }

    public JournalEntry updateJournalEntry(Long id, JournalEntry updatedEntry) {
        return journalEntryRepository.findById(id)
                .map(entry -> {
                    entry.setContent(updatedEntry.getContent());
                    entry.setMood(updatedEntry.getMood());
                    entry.setTimestamp(updatedEntry.getTimestamp());
                    return journalEntryRepository.save(entry);
                })
                .orElse(null);
    }

    public void deleteJournalEntry(Long id) {
        journalEntryRepository.deleteById(id);
    }

    // Mood trends over time (per day)
    public Map<LocalDate, Map<String, Long>> getMoodTrendsByDay(Long userId) {
        List<JournalEntry> entries = journalEntryRepository.findAll().stream()
            .filter(e -> e.getUser() != null && e.getUser().getId().equals(userId))
            .collect(Collectors.toList());
        Map<LocalDate, Map<String, Long>> trends = new HashMap<>();
        for (JournalEntry entry : entries) {
            LocalDate date = entry.getTimestamp().toLocalDate();
            String mood = entry.getMood();
            trends.computeIfAbsent(date, d -> new HashMap<>())
                  .merge(mood, 1L, Long::sum);
        }
        return trends;
    }

    // Most common moods (frequency)
    public Map<String, Long> getMoodFrequency(Long userId) {
        List<JournalEntry> entries = journalEntryRepository.findAll().stream()
            .filter(e -> e.getUser() != null && e.getUser().getId().equals(userId))
            .collect(Collectors.toList());
        return entries.stream()
            .collect(Collectors.groupingBy(JournalEntry::getMood, Collectors.counting()));
    }

    // Journal entry frequency (per day)
    public Map<LocalDate, Long> getEntryFrequencyByDay(Long userId) {
        List<JournalEntry> entries = journalEntryRepository.findAll().stream()
            .filter(e -> e.getUser() != null && e.getUser().getId().equals(userId))
            .collect(Collectors.toList());
        return entries.stream()
            .collect(Collectors.groupingBy(e -> e.getTimestamp().toLocalDate(), Collectors.counting()));
    }

    // Active days (days with at least one entry)
    public long getActiveDaysCount(Long userId) {
        return getEntryFrequencyByDay(userId).size();
    }
}
