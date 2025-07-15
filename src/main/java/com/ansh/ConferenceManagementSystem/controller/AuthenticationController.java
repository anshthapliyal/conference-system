package com.ansh.ConferenceManagementSystem.controller;

import com.ansh.ConferenceManagementSystem.dto.JwtRequest;
import com.ansh.ConferenceManagementSystem.dto.JwtResponse;
import com.ansh.ConferenceManagementSystem.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;
    private Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

    @CrossOrigin(origins = "*")
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody JwtRequest request) {
        JwtResponse response = authenticationService.doAuthenticate(request.getUsername(), request.getPassword());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}