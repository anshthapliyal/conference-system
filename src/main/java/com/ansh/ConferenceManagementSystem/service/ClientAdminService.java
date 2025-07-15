package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.ClientDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.Conference;

import java.util.List;

public interface ClientAdminService {
    List<ConferenceDTO> getConferencesAssignedToClientAdmin();
}
