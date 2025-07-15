package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.AdminDTO;
import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.enums.RoleType;
import com.ansh.ConferenceManagementSystem.repository.AuthorityRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SuperAdminServiceImpl implements SuperAdminService {

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;

    @Autowired
    public SuperAdminServiceImpl(UserRepository userRepository,
                                 AuthorityRepository authorityRepository, ModelMapper modelMapper, EmailService emailService) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public AdminDTO saveAdmin(AdminDTO adminDTO) {
        Set<String> authorityNames = new HashSet<>(adminDTO.getAuthorities());
        authorityNames.add(RoleType.ROLE_ADMIN.name());

        // Convert to Authority entities
        Set<Authority> authorities = authorityNames.stream()
                .map(name -> authorityRepository.findByName(name)
                        .orElseGet(() -> authorityRepository.save(new Authority(name))))
                .collect(Collectors.toSet());

        // Create and save the Admin entity
        User admin = new User();
        admin.setUsername(adminDTO.getUsername());
        admin.setEmail(adminDTO.getEmail());
        admin.setAuthorities(authorities);

        // Encrypt the password
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String pass = adminDTO.getPassword();
        admin.setPassword(encoder.encode(adminDTO.getPassword()));
        // Save admin
        User savedAdmin = userRepository.save(admin);
        //Send the email to Admin with Credentials
        String subject = "Welcome Aboard Admin "+ admin.getUsername()+ " ! Here are your credentials.";
        String body = "Username: " + admin.getUsername() + "\nPassword: " + pass + "\nPlease" +
                " sign in and reset your password. Thank You.";
        emailService.sendEmail(admin.getEmail(), subject, body);
        // Convert to DTO
        return modelMapper.map(savedAdmin, AdminDTO.class);
    }

//    @Override
//    public Set<Authority> findOrCreateAuthorities(Set<String> authorityNames) {
//        Set<Authority> result = new HashSet<>();
//        for (String name : authorityNames) {
//            Optional<Authority> existing = authorityRepository.findByName(name);
//            Authority authority = existing.orElseGet(() -> authorityRepository.save(new Authority(name)));
//            result.add(authority);
//        }
//        return result;
//    }


    @Override
    public List<AdminDTO> getAdmins() {
        List<User> admins = userRepository.findAllAdmins(); // Fetch admins from DB
        return admins.stream()
                .map(adminDTO -> modelMapper.map(adminDTO, AdminDTO.class))
                .collect(Collectors.toList()); // Collect into a list
    }

    @Transactional
    @Override
    public void deleteAdminByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("Admin not found with username: " + username);
        }

        // Check if the user is an Admin
        boolean isAdmin = false;
        for (Authority authority : user.getAuthorities()) {
            if (RoleType.ROLE_ADMIN.name().equals(authority.getName())) {
                isAdmin = true;
                break;
            }
        }

        if (!isAdmin) {
            throw new RuntimeException("User is not an admin: " + username);
        }

        userRepository.delete(user);
    }

    @Override
    public AdminDTO getAdminByUsername(String username) {
        User admin = userRepository.findByUsername(username);
        if (admin == null) {
            throw new UsernameNotFoundException("Admin not found: " + username);
        }
        return modelMapper.map(admin, AdminDTO.class);
    }

    @Transactional
    @Override
    public AdminDTO updateAdmin(String username, AdminDTO adminDTO) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User admin = userRepository.findByUsername(username);

        if (admin == null) {
            throw new UsernameNotFoundException("Admin not found: " + username);
        }

        StringBuilder updates = new StringBuilder();
        String toEmail = admin.getEmail(); // Default to current email if no updated email given

        // Check for updates and apply them
        if (adminDTO.getUsername() != null && !adminDTO.getUsername().equals(admin.getUsername())) {
            admin.setUsername(adminDTO.getUsername());
            updates.append("New Username: ").append(adminDTO.getUsername()).append("\n");
        }

        if (adminDTO.getAuthorities() != null) {
            Set<String> existingAuthorityNames = admin.getAuthorities().stream()
                    .map(Authority::getName)
                    .collect(Collectors.toSet());

            Set<String> newAuthorityNames = new HashSet<>(adminDTO.getAuthorities());

            if (!existingAuthorityNames.equals(newAuthorityNames)) {
                Set<Authority> authorities = adminDTO.getAuthorities().stream().map(name -> authorityRepository
                                .findByName(name).orElseGet(() -> authorityRepository.save(new Authority(name))))
                        .collect(Collectors.toSet());
                authorities.add(new Authority(RoleType.ROLE_ADMIN.name()));
                admin.setAuthorities(authorities);
                updates.append("New Privileges: ").append(adminDTO.getAuthorities()).append("\n");
            }
        }

        if (adminDTO.getEmail() != null && !adminDTO.getEmail().equals(admin.getEmail())) {
            admin.setEmail(adminDTO.getEmail());
            toEmail = adminDTO.getEmail(); // Update toEmail if changed
            updates.append("New Email: ").append(adminDTO.getEmail()).append("\n");
        }

        if (adminDTO.getPassword() != null && !adminDTO.getPassword().equals(admin.getPassword())) {
            admin.setPassword(encoder.encode(adminDTO.getPassword()));
            updates.append("New Password: ").append(adminDTO.getPassword()).append("\n");
        }
        // Check if any updates were made
        if (updates.length() == 0) {
            throw new RuntimeException("No updates given!");
        }
        // Send email notification
        String subject = "Updates For Admin " + admin.getUsername() + "!";
        emailService.sendEmail(toEmail, subject, updates.toString());
        // Save the updated admin and return the AdminDTO
        User updatedAdmin = userRepository.save(admin);
        return modelMapper.map(updatedAdmin, AdminDTO.class);
    }
}