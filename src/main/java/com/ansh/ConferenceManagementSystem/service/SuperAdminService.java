package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.AdminDTO;
import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.User;

import java.util.List;
import java.util.Set;

public interface SuperAdminService {
    public AdminDTO saveAdmin(AdminDTO adminDTO);
    List<AdminDTO> getAdmins();  // method to fetch admins
    void deleteAdminByUsername(String username);
    public AdminDTO getAdminByUsername(String username);
    AdminDTO updateAdmin(String username, AdminDTO adminDTO);
    //    public Set<Authority> findOrCreateAuthorities(Set<String> authorityNames);

}