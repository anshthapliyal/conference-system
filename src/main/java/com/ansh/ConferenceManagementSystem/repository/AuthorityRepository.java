package com.ansh.ConferenceManagementSystem.repository;

import com.ansh.ConferenceManagementSystem.entity.Authority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthorityRepository extends JpaRepository<Authority, Integer> {
    Optional<Authority> findByName(String name);
}