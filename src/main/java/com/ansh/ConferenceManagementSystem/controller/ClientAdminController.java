package com.ansh.ConferenceManagementSystem.controller;

import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.service.ClientAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.CLIENT_ADMIN;

@RestController
@RequestMapping("/clientadmin")
public class ClientAdminController {

    private final ClientAdminService clientAdminService;

    @Autowired
    public ClientAdminController(ClientAdminService clientAdminService) {
        this.clientAdminService = clientAdminService;
    }

    @GetMapping("/conferences")
    @PreAuthorize("hasRole('"+CLIENT_ADMIN+"')")
    public List<ConferenceDTO> getAssignedConferences() {
        return clientAdminService.getConferencesAssignedToClientAdmin();
    }
}