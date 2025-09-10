package com.myGirlsApp.girlsApp.repository;

import com.myGirlsApp.girlsApp.model.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
}
