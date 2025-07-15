package com.ansh.ConferenceManagementSystem.entity;

// Opt-In Approvals
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidate_conference")
public class CandidateConference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidate_conference_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate; // Candidate requesting approval

    @ManyToOne
    @JoinColumn(name = "conference_id", nullable = false)
    private Conference conference;

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private User admin; // Admin who approves registration

    @Column(nullable = true)
    private LocalDateTime approvedAt; // Null if not approved yet

    @Column(nullable = false)
    private boolean isApproved;

    // Default constructor
    public CandidateConference() {
        this.isApproved = false;
    }

    // Parameterized constructor
    public CandidateConference(User candidate, Conference conference) {
        this.candidate = candidate;
        this.conference = conference;
        this.isApproved = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getCandidate() {
        return candidate;
    }

    public void setCandidate(User candidate) {
        this.candidate = candidate;
    }

    public Conference getConference() {
        return conference;
    }

    public void setConference(Conference conference) {
        this.conference = conference;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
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
