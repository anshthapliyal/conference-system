package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.JwtResponse;

public interface AuthenticationService {
    public JwtResponse doAuthenticate(String email, String password);

}
