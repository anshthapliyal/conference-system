package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;

import java.util.List;

public interface CandidateService {

    List<ConferenceDTO> viewAllConferences();

    void requestConferenceRegistration(Long conferenceId);

    void updateCandidateDetails(CandidateDTO updatedDTO);

    CandidateDTO getCandidateDetails();

    //void registerForOpenConference(String username, Long conferenceId);

    //void requestOptInConferenceRegistration(String username, Long conferenceId);
}
