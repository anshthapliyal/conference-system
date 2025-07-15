package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.CandidateConferenceDTO;
import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.dto.ClientDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.CandidateConference;

import java.util.List;

public interface AdminService {
    CandidateDTO addCandidate(CandidateDTO candidateDTO);
    List<CandidateDTO> getAllCandidates();
    CandidateDTO getCandidateById(Long id);
    CandidateDTO updateCandidate(Long id, CandidateDTO candidateDTO);
    void deleteCandidate(Long id);
    public List<CandidateConferenceDTO> getAllConferenceApprovals();
    void approveCandidateForConference(String candidateUsername, Long conferenceId);

    ClientDTO addClientAdmin(ClientDTO clientDTO);
    ClientDTO updateClientAdmin(long id, ClientDTO clientDTO);

    void createConference(ConferenceDTO conferenceDTO);

    ClientDTO getSingleClient(long id);

    List<ClientDTO> getAllClients();

    ClientDTO deleteClientAdmin(long id);

    List<ConferenceDTO> getAllConferences();
}

