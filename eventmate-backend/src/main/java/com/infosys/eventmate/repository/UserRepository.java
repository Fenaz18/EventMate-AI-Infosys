package com.infosys.eventmate.repository;

//The Database Manager
//Talks to the database
//Saves, finds, and deletes users


import com.infosys.eventmate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    // Check if email already exists
    boolean existsByEmail(String email);
}