package com.myGirlsApp.girlsApp.repository;

import com.myGirlsApp.girlsApp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
