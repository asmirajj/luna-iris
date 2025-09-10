package com.myGirlsApp.girlsApp.controller;

import com.myGirlsApp.girlsApp.model.MenstrualCycle;
import com.myGirlsApp.girlsApp.service.MenstrualCycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/menstrual-cycles")
public class MenstrualCycleController {
    private final MenstrualCycleService menstrualCycleService;

    @Autowired
    public MenstrualCycleController(MenstrualCycleService menstrualCycleService) {
        this.menstrualCycleService = menstrualCycleService;
    }

    @PostMapping
    public ResponseEntity<MenstrualCycle> createCycle(@RequestBody MenstrualCycle cycle) {
        return ResponseEntity.ok(menstrualCycleService.createCycle(cycle));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenstrualCycle> getCycle(@PathVariable Long id) {
        Optional<MenstrualCycle> cycle = menstrualCycleService.getCycle(id);
        return cycle.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<MenstrualCycle> getAllCycles() {
        return menstrualCycleService.getAllCycles();
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenstrualCycle> updateCycle(@PathVariable Long id, @RequestBody MenstrualCycle updatedCycle) {
        MenstrualCycle cycle = menstrualCycleService.updateCycle(id, updatedCycle);
        if (cycle == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cycle);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCycle(@PathVariable Long id) {
        menstrualCycleService.deleteCycle(id);
        return ResponseEntity.noContent().build();
    }
}
