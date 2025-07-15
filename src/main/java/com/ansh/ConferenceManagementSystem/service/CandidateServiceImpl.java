package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.CandidateConference;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
//import com.ansh.ConferenceManagementSystem.exception.ConferenceNotFoundException;
//import com.ansh.ConferenceManagementSystem.exception.UserNotFoundException;
import com.ansh.ConferenceManagementSystem.exception.ResourceNotFoundException;
import com.ansh.ConferenceManagementSystem.repository.CandidateConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.ConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CandidateServiceImpl implements CandidateService {

    private final UserRepository userRepository;
    private final ConferenceRepository conferenceRepository;
    private final CandidateConferenceRepository candidateConferenceRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public CandidateServiceImpl(UserRepository userRepository, ConferenceRepository conferenceRepository,
                                CandidateConferenceRepository candidateConferenceRepository,
                                ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.conferenceRepository = conferenceRepository;
        this.candidateConferenceRepository = candidateConferenceRepository;
        this.modelMapper = modelMapper;
    }

    //Opt-in and Open
    @Override
    public List<ConferenceDTO> viewAllConferences() {
        List<Conference> list = conferenceRepository.findAll();
        List<ConferenceDTO> conferenceDTOList = list.stream()
                .map(conference -> modelMapper.map(conference, ConferenceDTO.class))
                .collect(Collectors.toList());
        return conferenceDTOList;
    }

    @Override
    public void requestConferenceRegistration(Long conferenceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User candidate = userRepository.findByUsername(authentication.getName());
        if (candidate == null) {
            throw new RuntimeException("Candidate with username " + authentication.getName() + " not found.");
        }
        Conference conference = conferenceRepository.findById(conferenceId)
                .orElseThrow(() -> new RuntimeException("Conference not found"));
        if (conference.getIsOptIn()) {
            // Check if request already exists
            Optional<CandidateConference> existingRequest = candidateConferenceRepository
                    .findByCandidateAndConference(candidate, conference);

            if (existingRequest.isPresent()) {
                throw new IllegalStateException("Request for this conference already exists.");
            }

            CandidateConference request = new CandidateConference(candidate, conference);
            candidateConferenceRepository.save(request);
        }
        if (!conference.getIsOptIn()) { //Open
            candidate.getConferences().add(conference);
            userRepository.save(candidate);
        }
    }

    @Override
    @Transactional
    public void updateCandidateDetails(CandidateDTO updatedDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        if (user == null) {
            throw new RuntimeException("Candidate not found");
        }
        user.setUsername(updatedDTO.getUsername());
        user.setPassword(passwordEncoder.encode(updatedDTO.getPassword()));
        userRepository.save(user);
    }

    @Override
    public CandidateDTO getCandidateDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository.findByUsername(username);
        CandidateDTO candidateDTO = modelMapper.map(user, CandidateDTO.class);
        return candidateDTO;
    }
}

//@Override
//    @Transactional
//    public void registerForOpenConference(String username, Long conferenceId) {
//        User candidate = userRepository.findByUsername(username);
//        if (candidate == null) {
//            throw new RuntimeException("Candidate with username " + username + " not found.");
//        }
//
//        Conference conference = conferenceRepository.findById(conferenceId)
//                .orElseThrow(() -> new RuntimeException("Conference not found"));
//
//        if (conference.isOptIn()) {
//            throw new IllegalStateException("This is an Opt-in conference. Request approval instead.");
//        }
//
//        candidate.getConferences().add(conference);
//        userRepository.save(candidate);
//    }
//
//    @Override
//    @Transactional
//    public void requestOptInConferenceRegistration(String username, Long conferenceId) {
//        User candidate = userRepository.findByUsername(username);
//        if (candidate == null) {
//            throw new ResourceNotFoundException("Candidate with username " + username + " not found.");
//        }
//
//        Conference conference = conferenceRepository.findById(conferenceId)
//                .orElseThrow(() -> new ResourceNotFoundException("Conference with ID " + conferenceId + " not found."));
//
//        if (!conference.isOptIn()) {
//            throw new IllegalArgumentException("This conference is not an Opt-In conference.");
//        }
//
//        // Check if request already exists
//        Optional<CandidateConference> existingRequest = candidateConferenceRepository
//                .findByCandidateAndConference(candidate, conference);
//
//        if (existingRequest.isPresent()) {
//            throw new IllegalStateException("Request for this conference already exists.");
//        }
//
//        CandidateConference request = new CandidateConference(candidate, conference);
//        candidateConferenceRepository.save(request);
//    }

//    @Override
//    public CandidateDTO getCandidateDetails(String username) {
//        User user = userRepository.findByUsername(username);
//        if (user == null) {
//            throw new RuntimeException("Candidate not found");
//        }
//
//        return new CandidateDTO(user.getId(), user.getUsername(), user.getPassword());
//    }