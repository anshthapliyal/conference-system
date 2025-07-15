package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.repository.ConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientAdminServiceImpl implements ClientAdminService {

    private final UserRepository userRepository;
    private final ConferenceRepository conferenceRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ClientAdminServiceImpl(UserRepository userRepository, ConferenceRepository conferenceRepository,
                                  ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.conferenceRepository = conferenceRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<ConferenceDTO> getConferencesAssignedToClientAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUsername(authentication.getName());

        return conferenceRepository.findByClientAdmin(user).stream()
                .map(conference -> modelMapper.map(conference, ConferenceDTO.class))
                .collect(Collectors.toList());
    }
}
