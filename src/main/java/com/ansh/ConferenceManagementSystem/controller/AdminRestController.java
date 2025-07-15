package com.ansh.ConferenceManagementSystem.controller;

import com.ansh.ConferenceManagementSystem.dto.*;
import com.ansh.ConferenceManagementSystem.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.*;

@RestController
@RequestMapping("/admin")
public class AdminRestController {

    private final AdminService adminService;

    @Autowired
    public AdminRestController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/candidates")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+ADD_CANDIDATE+"')")
    public ResponseEntity<CandidateDTO> addCandidate(@RequestBody CandidateDTO candidateDTO) {
        CandidateDTO savedCandidate = adminService.addCandidate(candidateDTO);
        return ResponseEntity.ok(savedCandidate);
    }

    @GetMapping("/candidates")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+VIEW_CANDIDATE+"')")
    public ResponseEntity<List<CandidateDTO>> getAllCandidates() {
        return ResponseEntity.ok(adminService.getAllCandidates());
    }

    @GetMapping("/candidates/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+VIEW_CANDIDATE+"')")
    public ResponseEntity<CandidateDTO> getCandidateById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getCandidateById(id));
    }

    @PutMapping("/candidates/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+UPDATE_CANDIDATE+"')")
    public ResponseEntity<CandidateDTO> updateCandidate(@PathVariable Long id, @RequestBody CandidateDTO candidateDTO) {
        return ResponseEntity.ok(adminService.updateCandidate(id, candidateDTO));
    }

    @DeleteMapping("/candidates/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+DELETE_CANDIDATE+"')")
    public ResponseEntity<String> deleteCandidate(@PathVariable Long id) {
        adminService.deleteCandidate(id);
        return ResponseEntity.ok("Candidate deleted successfully.");
    }

    @PostMapping("/candidates/approve")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+APPROVE_CANDIDATE+"')")
    public ResponseEntity<String> approveOptInRequest(@RequestBody ConferenceApprovalRequestDTO requestDTO) {
        adminService.approveCandidateForConference(requestDTO.getCandidateUsername(), requestDTO.getConferenceId());
        return ResponseEntity.ok("Candidate approved for the conference.");
    }

    @GetMapping("/candidates/approvals")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+APPROVE_CANDIDATE+"')")
    public ResponseEntity<List<CandidateConferenceDTO>> getAllConferenceApprovals() {
        List<CandidateConferenceDTO> approvals = adminService.getAllConferenceApprovals();
        return ResponseEntity.ok(approvals);
    }

    @PostMapping("/conferences")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+ADD_CONFERENCE+"')")
    public ResponseEntity<String> createConference(@RequestBody ConferenceDTO conferenceDTO) {
        adminService.createConference(conferenceDTO);
        return ResponseEntity.ok("Conference created successfully");
    }
    @GetMapping("/conferences")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+VIEW_CONFERENCE+"')")
    public ResponseEntity<List<ConferenceDTO>> getAllConferences(){
        List<ConferenceDTO> conferenceDTOList = adminService.getAllConferences();
        return ResponseEntity.ok(conferenceDTOList);
    }

    @PostMapping("/clientadmin")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+ADD_CLIENT_ADMIN+"')")
    public ResponseEntity<ClientDTO> addClient(@RequestBody ClientDTO clientDTO){
        ClientDTO savedClient = adminService.addClientAdmin(clientDTO);
        return ResponseEntity.ok(savedClient);
    }

    @PutMapping("/clientadmin/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+UPDATE_CLIENT_ADMIN+"')")
    public ResponseEntity<ClientDTO> updateClient(@PathVariable long id, @RequestBody ClientDTO clientDTO){
        return ResponseEntity.ok(adminService.updateClientAdmin(id, clientDTO));
    }

    @GetMapping("/clientadmin/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+VIEW_CLIENT_ADMIN+"')")
    public ResponseEntity<ClientDTO> getSingleClient(@PathVariable long id){
        return ResponseEntity.ok(adminService.getSingleClient(id));
    }

    @GetMapping("/clientadmin")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+VIEW_CLIENT_ADMIN+"')")
    public ResponseEntity<List<ClientDTO>> getAllClientAdmins(){
        return ResponseEntity.ok(adminService.getAllClients());
    }

    @DeleteMapping("/clientadmin/{id}")
    @PreAuthorize("hasRole('"+ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_ADMIN_ACCESS+"','"+DELETE_CLIENT_ADMIN+"')")
    public ResponseEntity<ClientDTO> deleteClientAdmin(@PathVariable long id){
        return ResponseEntity.ok(adminService.deleteClientAdmin(id));
    }
}
