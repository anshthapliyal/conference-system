package com.ansh.ConferenceManagementSystem.dto;

public class ConferenceApprovalRequestDTO {
    private String candidateUsername;
    private Long conferenceId;

    public ConferenceApprovalRequestDTO() {}

    public ConferenceApprovalRequestDTO(String candidateUsername, Long conferenceId) {
        this.candidateUsername = candidateUsername;
        this.conferenceId = conferenceId;
    }

    public String getCandidateUsername() {
        return candidateUsername;
    }

    public void setCandidateUsername(String candidateUsername) {
        this.candidateUsername = candidateUsername;
    }

    public Long getConferenceId() {
        return conferenceId;
    }

    public void setConferenceId(Long conferenceId) {
        this.conferenceId = conferenceId;
    }
}
