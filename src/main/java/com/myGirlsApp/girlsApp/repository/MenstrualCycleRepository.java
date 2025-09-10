package com.myGirlsApp.girlsApp.repository;

import com.myGirlsApp.girlsApp.model.MenstrualCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenstrualCycleRepository extends JpaRepository<MenstrualCycle, Long> {
    List<MenstrualCycle> findByUserIdOrderByStartDateDesc(Long userId);
}
