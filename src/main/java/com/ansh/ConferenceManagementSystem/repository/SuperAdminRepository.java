package com.ansh.ConferenceManagementSystem.repository;

import com.ansh.ConferenceManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SuperAdminRepository extends JpaRepository<User, Long> {
//    Optional<User> findByUsername(String username); // Useful for authentication
}
