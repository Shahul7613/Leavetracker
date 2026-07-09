package com.example.demo.repository;

import com.example.demo.entity.SchoolUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SchoolUserRepository extends JpaRepository<SchoolUser, Long> {
    Optional<SchoolUser> findByUsername(String username);
}
