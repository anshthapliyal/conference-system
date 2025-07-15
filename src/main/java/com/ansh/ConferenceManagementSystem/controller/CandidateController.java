package com.ansh.ConferenceManagementSystem.controller;

import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.service.CandidateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.*;

@RestController
@RequestMapping("/candidate")
public class CandidateController {

    private final CandidateService candidateService;

    @Autowired
    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    // View all conferences (Open + Opt-in)
    @GetMapping("/conferences")
    @PreAuthorize("hasRole('"+CANDIDATE+"') " +
            "and hasAuthority('"+VIEW_CONFERENCE+"')")
    public ResponseEntity<List<ConferenceDTO>> viewAllConferences() {
        List<ConferenceDTO> conferences = candidateService.viewAllConferences();
        return ResponseEntity.ok(conferences);
    }
    // Register directly for an open conference or Request approval for opt-in conference
    @PostMapping("/register/{conferenceId}")
    @PreAuthorize("hasRole('"+CANDIDATE+"') " +
            "and hasAuthority('"+REQUEST_CONFERENCE+"')")
    public ResponseEntity<String> requestConferenceRegistration(@PathVariable Long conferenceId) {
        candidateService.requestConferenceRegistration(conferenceId);
        return ResponseEntity.ok("Request for conference submitted. If Opt-In, Awaiting Admin approval.");
    }

    // View own profile
    @GetMapping("/details")
    @PreAuthorize("hasRole('"+CANDIDATE+"')")
    public ResponseEntity<CandidateDTO> getCandidateDetails() {
        CandidateDTO candidateDetails = candidateService.getCandidateDetails();
        return ResponseEntity.ok(candidateDetails);
    }

    // Update own profile
    @PutMapping("/update")
    @PreAuthorize("hasRole('"+CANDIDATE+"')")
    public ResponseEntity<String> updateCandidateDetails(
            @RequestBody CandidateDTO updatedDTO) {
        candidateService.updateCandidateDetails(updatedDTO);
        return ResponseEntity.ok("Candidate details updated successfully.");
    }
}

//
//
//    @PostMapping("/{username}/register/open/{conferenceId}")
//    public ResponseEntity<String> registerForOpenConference(
//            @PathVariable String username,
//            @PathVariable Long conferenceId) {
//        candidateService.registerForOpenConference(username, conferenceId);
//        return ResponseEntity.ok("Successfully registered for the open conference.");
//    }
//    @PostMapping("/{username}/register/optin/{conferenceId}")
//    public ResponseEntity<String> requestOptInConferenceRegistration(
//            @PathVariable String username,
//            @PathVariable Long conferenceId) {
//        candidateService.requestOptInConferenceRegistration(username, conferenceId);
//        return ResponseEntity.ok("Request for Opt-in conference submitted. Awaiting Admin approval.");
//    }

