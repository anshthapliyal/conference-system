package com.ansh.ConferenceManagementSystem.repository;

import com.ansh.ConferenceManagementSystem.entity.CandidateConference;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateConferenceRepository extends JpaRepository<CandidateConference, Long> {

    Optional<CandidateConference> findByCandidateAndConference(User candidate, Conference conference);

    List<CandidateConference> findAllByCandidate(User candidate);

    List<CandidateConference> findAllByConference(Conference conference);

    List<CandidateConference> findAllByIsApprovedFalse(); // Pending requests

    List<CandidateConference> findAllByAdmin(User admin);
}
