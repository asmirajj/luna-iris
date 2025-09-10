package com.myGirlsApp.girlsApp.repository;

import com.myGirlsApp.girlsApp.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
}
