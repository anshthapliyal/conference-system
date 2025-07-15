package com.ansh.ConferenceManagementSystem.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public class CandidateConferenceDTO {

    private Long id;
    private Long candidateId;
    private Long conferenceId;
    private Long adminId; // can be null
    private LocalDateTime approvedAt; // can be null
    private boolean isApproved;

    // Constructors
    public CandidateConferenceDTO() {}

    public CandidateConferenceDTO(Long id, Long candidateId, Long conferenceId, Long adminId, LocalDateTime approvedAt, boolean isApproved) {
        this.id = id;
        this.candidateId = candidateId;
        this.conferenceId = conferenceId;
        this.adminId = adminId;
        this.approvedAt = approvedAt;
        this.isApproved = isApproved;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(Long candidateId) {
        this.candidateId = candidateId;
    }

    public Long getConferenceId() {
        return conferenceId;
    }

    public void setConferenceId(Long conferenceId) {
        this.conferenceId = conferenceId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public boolean isApproved() {
        return isApproved;
    }

    public void setApproved(boolean approved) {
        isApproved = approved;
    }
}