package com.ansh.ConferenceManagementSystem.repository;

import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.enums.ConferenceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConferenceRepository extends JpaRepository<Conference, Long> {

    List<Conference> findByClientAdmin(User user);


    //List<Conference> findByType(ConferenceType type);
}
