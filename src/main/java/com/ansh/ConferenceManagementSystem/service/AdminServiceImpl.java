package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.*;
import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.entity.CandidateConference;
import com.ansh.ConferenceManagementSystem.enums.RoleType;
import com.ansh.ConferenceManagementSystem.exception.ResourceNotFoundException;
import com.ansh.ConferenceManagementSystem.repository.CandidateConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.ConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.AuthorityRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final ModelMapper modelMapper;
    private final CandidateConferenceRepository candidateConferenceRepository;
    private final ConferenceRepository conferenceRepository;
    private final EmailService emailService;

    @Autowired
    public AdminServiceImpl(UserRepository userRepository, AuthorityRepository authorityRepository, ModelMapper modelMapper,
                            CandidateConferenceRepository candidateConferenceRepository,
                            ConferenceRepository conferenceRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.modelMapper = modelMapper;
        this.candidateConferenceRepository = candidateConferenceRepository;
        this.conferenceRepository = conferenceRepository;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public CandidateDTO addCandidate(CandidateDTO candidateDTO) {
        User candidate = modelMapper.map(candidateDTO, User.class);
        String pass = candidateDTO.getPassword();

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        candidate.setPassword(passwordEncoder.encode(candidateDTO.getPassword()));

        List<String> dtoAuthorities = candidateDTO.getAuthorities();
        Set<Authority> authorities =  new HashSet<>();

        if(dtoAuthorities != null){
            authorities = dtoAuthorities.stream().map(name -> authorityRepository.findByName(name)
                    .orElseGet(() -> authorityRepository.save(new Authority(name)))).collect(Collectors.toSet());
        }

        Authority candidateAuthority = authorityRepository.findByName(RoleType.ROLE_CANDIDATE.name())
                .orElseGet(() -> authorityRepository.save(new Authority(RoleType.ROLE_CANDIDATE.name())));

        authorities.add(candidateAuthority);

        candidate.setAuthorities(authorities);
        User savedCandidate = userRepository.save(candidate);

        String subject = "Welcome Aboard Candidate "+ candidateDTO.getUsername()+ " ! Here are your credentials.";
        String body = "Username: " + candidateDTO.getUsername() + "\nPassword: " + pass + "\nPlease" +
                " sign in and reset your password. You can view all Conferences now. Thank You.";
        emailService.sendEmail(candidateDTO.getEmail(), subject, body);

        //converting back to dto
        return modelMapper.map(savedCandidate, CandidateDTO.class);
    }

    @Override
    public ClientDTO addClientAdmin(ClientDTO clientDTO) {
        User client = modelMapper.map(clientDTO, User.class);
        String pass = clientDTO.getPassword();

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        client.setPassword(passwordEncoder.encode(clientDTO.getPassword()));

        List<String> dtoAuthorities = clientDTO.getAuthorities();
        Set<Authority> authorities =  new HashSet<>();

        if(dtoAuthorities!=null){
            authorities = clientDTO.getAuthorities().stream().map(name -> authorityRepository
                            .findByName(name).orElseGet(() -> authorityRepository.save(new Authority(name))))
                    .collect(Collectors.toSet());
        }

        Authority clientAuthority = authorityRepository.findByName(RoleType.ROLE_CLIENTADMIN.name())
                .orElseGet(() -> authorityRepository.save((new Authority(RoleType.ROLE_CANDIDATE.name()))));

        authorities.add(clientAuthority);

        client.setAuthorities(authorities);
        User savedClient = userRepository.save(client);

        String subject = "Welcome Aboard Client Admin "+ clientDTO.getUsername()+ " ! Here are your credentials.";
        String body = "Username: " + clientDTO.getUsername() + "\nPassword: " + pass + "\nPlease" +
                " sign in and reset your password. You can manage the Conferences now. Thank You.";
        emailService.sendEmail(clientDTO.getEmail(), subject, body);

        return modelMapper.map(savedClient, ClientDTO.class);
    }

    @Override
    public List<CandidateDTO> getAllCandidates() {
        List<User> candidates = userRepository.findAllCandidates(RoleType.ROLE_CANDIDATE.name());
        return candidates.stream()
                .map(candidate -> modelMapper.map(candidate, CandidateDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public CandidateDTO getCandidateById(Long id) {
        User candidate = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID: " + id));
        return modelMapper.map(candidate, CandidateDTO.class);
    }

    @Transactional
    @Override
    public CandidateDTO updateCandidate(Long id, CandidateDTO candidateDTO) {

        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User existingCandidate = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Candidate not found with ID: " + id));

        StringBuilder updates = new StringBuilder();
        String toEmail = existingCandidate.getEmail(); // Default to current email if no updated email given

        // Check for updates and apply them
        if (candidateDTO.getUsername() != null && !candidateDTO.getUsername().equals(existingCandidate.getUsername())) {
            existingCandidate.setUsername(candidateDTO.getUsername());
            updates.append("New Username: ").append(candidateDTO.getUsername()).append("\n");
        }

        if (candidateDTO.getAuthorities() != null) {
            Set<String> existingAuthorityNames = existingCandidate.getAuthorities().stream()
                    .map(Authority::getName)
                    .collect(Collectors.toSet());

            Set<String> newAuthorityNames = new HashSet<>(candidateDTO.getAuthorities());

            if (!existingAuthorityNames.equals(newAuthorityNames)) {
                Set<Authority> authorities = candidateDTO.getAuthorities().stream()
                        .map(name -> authorityRepository.findByName(name)
                                .orElseGet(() -> authorityRepository.save(new Authority(name))))
                        .collect(Collectors.toSet());
                authorities.add(new Authority(RoleType.ROLE_CANDIDATE.name()));
                existingCandidate.setAuthorities(authorities);
                updates.append("New Privileges: ").append(candidateDTO.getAuthorities()).append("\n");
            }
        }


        if (candidateDTO.getEmail() != null && !candidateDTO.getEmail().equals(existingCandidate.getEmail())) {
            existingCandidate.setEmail(candidateDTO.getEmail());
            toEmail = candidateDTO.getEmail(); // Update toEmail if changed
            updates.append("New Email: ").append(candidateDTO.getEmail()).append("\n");
        }

        if (candidateDTO.getPassword() != null && !candidateDTO.getPassword().equals(existingCandidate.getPassword())) {
            existingCandidate.setPassword(passwordEncoder.encode(candidateDTO.getPassword()));
            updates.append("New Password: ").append(candidateDTO.getPassword()).append("\n");
        }
        // Check if any updates were made
        if (updates.length() == 0) {
            throw new RuntimeException("No updates given!");
        }
        // Send email notification
        String subject = "Updates For Candidate " + existingCandidate.getUsername() + "!";
        emailService.sendEmail(toEmail, subject, updates.toString());
        User updatedCandidate = userRepository.save(existingCandidate);
        return modelMapper.map(updatedCandidate, CandidateDTO.class);
    }

    @Transactional
    @Override
    public ClientDTO updateClientAdmin(long id, ClientDTO clientDTO) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        User existingClient = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client Admin not found with ID: " + id));

        StringBuilder updates = new StringBuilder();
        String toEmail = existingClient.getEmail(); // Default to current email if no updated email given

        // Check for updates and apply them
        if (clientDTO.getUsername() != null && !clientDTO.getUsername().equals(existingClient.getUsername())) {
            existingClient.setUsername(clientDTO.getUsername());
            updates.append("New Username: ").append(clientDTO.getUsername()).append("\n");
        }

        if (clientDTO.getAuthorities() != null) {
            Set<String> existingAuthorityNames = existingClient.getAuthorities().stream()
                    .map(Authority::getName)
                    .collect(Collectors.toSet());

            Set<String> newAuthorityNames = new HashSet<>(clientDTO.getAuthorities());

            if (!existingAuthorityNames.equals(newAuthorityNames)) {
                Set<Authority> authorities = clientDTO.getAuthorities().stream()
                        .map(name -> authorityRepository.findByName(name)
                                .orElseGet(() -> authorityRepository.save(new Authority(name))))
                        .collect(Collectors.toSet());
                authorities.add(new Authority(RoleType.ROLE_CLIENTADMIN.name()));
                existingClient.setAuthorities(authorities);
                updates.append("New Privileges: ").append(clientDTO.getAuthorities()).append("\n");
            }
        }


        if (clientDTO.getEmail() != null && !clientDTO.getEmail().equals(existingClient.getEmail())) {
            existingClient.setEmail(clientDTO.getEmail());
            toEmail = clientDTO.getEmail(); // Update toEmail if changed
            updates.append("New Email: ").append(clientDTO.getEmail()).append("\n");
        }

        if (clientDTO.getPassword() != null && !clientDTO.getPassword().equals(existingClient.getPassword())) {
            existingClient.setPassword(passwordEncoder.encode(clientDTO.getPassword()));
            updates.append("New Password: ").append(clientDTO.getPassword()).append("\n");
        }
        // Check if any updates were made
        if (updates.length() == 0) {
            throw new RuntimeException("No updates given!");
        }
        // Send email notification
        String subject = "Updates For Client Admin " + existingClient.getUsername() + "!";
        emailService.sendEmail(toEmail, subject, updates.toString());

        User updatedCandidate = userRepository.save(existingClient);
        return modelMapper.map(updatedCandidate, ClientDTO.class);
    }

    @Transactional
    @Override
    public void deleteCandidate(Long id) {
        User candidate = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID: " + id));
        userRepository.delete(candidate);
    }

    @Override
    public List<CandidateConferenceDTO> getAllConferenceApprovals() {
        List<CandidateConference> candidateConferenceList = candidateConferenceRepository.findAll();
        return candidateConferenceList.stream().map(candidateConference -> modelMapper.map(candidateConference, CandidateConferenceDTO.class)).collect(Collectors.toList());
    }

    @Override
    public void approveCandidateForConference(String candidateUsername, Long conferenceId) {
        User candidate = userRepository.findByUsername(candidateUsername);
        if (candidate == null) {
            throw new RuntimeException("Candidate not found with username: " + candidateUsername);
        }

        Optional<Conference> optionalConference = conferenceRepository.findById(conferenceId);
        if (optionalConference.isEmpty()) {
            throw new RuntimeException("Conference not found with ID: " + conferenceId);
        }

        Conference conference = optionalConference.get();

        // Ensure this conference is opt-in
        if (!conference.getIsOptIn()) {
            throw new RuntimeException("This is not an opt-in conference.");
        }

        // Get the approval record
        CandidateConference candidateConference =
                candidateConferenceRepository.findByCandidateAndConference(candidate, conference)
                        .orElseThrow(() -> new RuntimeException("No approval request found for this candidate and conference."));

        if (candidateConference.isApproved()) {
            throw new RuntimeException("Candidate already approved for this conference.");
        }
        //For Approving
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        candidateConference.setApproved(true);
        candidateConference.setAdmin(userRepository.findByUsername(authentication.getName()));
        candidateConference.setApprovedAt(LocalDateTime.now());

        candidate.getConferences().add(conference);  //FOr Many to Many Mapping
        userRepository.save(candidate);
        candidateConferenceRepository.save(candidateConference);

        String subject = "Welcome To Conference "+ candidate.getUsername();
        String body = "Here are your Approved Conference Details: " +
                "\nManager Client Admin: " + conference.getClientAdmin().getUsername() + "\nClient Admin Contact: "+
                conference.getClientAdmin().getEmail() + "\nConference Title: " + conference.getTitle() +
                "\nDescription: " + conference.getDescription() + "\nMode: "+conference.getMode()+
                "\nStart Time: "+conference.getStartTime()+"\nEnd Time: "+
                conference.getEndTime();
        emailService.sendEmail(candidate.getEmail(), subject, body);

    }

    @Transactional
    @Override
    public void createConference(ConferenceDTO conferenceDTO) {
        // Find the ClientAdmin user by username
        User clientAdmin = userRepository.findByUsername(conferenceDTO.getClientAdminUsername());

        if (clientAdmin == null) {
            throw new IllegalArgumentException("ClientAdmin with username '" + conferenceDTO.getClientAdminUsername() + "' not found.");
        }

        // Ensure the user has ROLE_CLIENTADMIN
        boolean hasClientAdminRole = clientAdmin.getAuthorities().stream()
                .anyMatch(role -> role.getName().equals("ROLE_CLIENTADMIN"));

        if (!hasClientAdminRole) {
            throw new IllegalArgumentException("User '" + conferenceDTO.getClientAdminUsername() + "' is not a ClientAdmin.");
        }

        if (conferenceDTO.getStartTime().isAfter(conferenceDTO.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Create a new Conference entity
        Conference conference = new Conference();
        conference.setTitle(conferenceDTO.getTitle());
        conference.setDescription(conferenceDTO.getDescription());
        conference.setMode(conferenceDTO.getMode());
        conference.setIsOptIn(conferenceDTO.getIsOptIn());
        conference.setStartTime(conferenceDTO.getStartTime());
        conference.setEndTime(conferenceDTO.getEndTime());
        conference.setClientAdmin(clientAdmin);// Set the client admin

        //Send email to client admin about their inclusion in the conference

        String subject = "Welcome Aboard Conference Client Admin "+ clientAdmin.getUsername();
        String body = "Here are your Appointed Conference Details: " + "\nClient Admin: " + clientAdmin.getUsername() + "\nConference Title: " + conferenceDTO.getTitle() + "\nDescription: "
                + conferenceDTO.getDescription() + "\nMode: "+conferenceDTO.getMode()+"\nType: "+conferenceDTO.getIsOptIn()+
                "\nStart Time: "+conferenceDTO.getStartTime()+"\nEnd Time: "+conferenceDTO.getEndTime();
        emailService.sendEmail(clientAdmin.getEmail(), subject, body);

        // Save the conference
        conferenceRepository.save(conference);
    }

    @Override
    public ClientDTO getSingleClient(long id) {
        User clientAdmin = userRepository.findById(id).get();
        if(clientAdmin == null){
            throw new UsernameNotFoundException("Client Admin with id "+id+" not found.");
        }
        return modelMapper.map(clientAdmin, ClientDTO.class);
    }

    @Override
    public List<ClientDTO> getAllClients() {
        List<User> users = userRepository.findAllClientAdmins();
        return users.stream().map(client->modelMapper.map(client,ClientDTO.class)).collect(Collectors.toList());
    }

    @Override
    public ClientDTO deleteClientAdmin(long id) {
        User clientadmin = userRepository.findClientById(id);
        if(clientadmin==null){
            throw new UsernameNotFoundException("Client Admin not found with id "+id);
        }
        ClientDTO clientDTO = modelMapper.map(clientadmin, ClientDTO.class);
        userRepository.delete(clientadmin);
        return clientDTO;
    }

    @Override
    public List<ConferenceDTO> getAllConferences() {
        List<Conference> conferences = conferenceRepository.findAll();
        return conferences.stream().map(conference -> modelMapper
                .map(conference, ConferenceDTO.class)).collect(Collectors.toList());
    }
}
