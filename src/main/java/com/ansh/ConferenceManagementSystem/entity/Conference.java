package com.ansh.ConferenceManagementSystem.entity;

import com.ansh.ConferenceManagementSystem.enums.ConferenceMode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "conferences")
public class Conference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conference_id")
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ConferenceMode mode; // ONLINE, OFFLINE, HYBRID

    @Column(nullable = false)
    private boolean isOptIn; // true -> requires Admin approval, false -> Open registration

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @CreationTimestamp
    @Column(nullable = false)
    private Date created_at;

    @UpdateTimestamp
    @Column(nullable = false)
    private Date updatedAt;

    @ManyToMany(mappedBy = "conferences")
    private Set<User> participants = new HashSet<>();

    @ManyToOne  //For CLient Admin
    @JoinColumn(name = "client_admin_id")
    private User clientAdmin;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ConferenceMode getMode() {
        return mode;
    }

    public void setMode(ConferenceMode mode) {
        this.mode = mode;
    }

    public boolean getIsOptIn() {
        return isOptIn;
    }

    public void setIsOptIn(boolean optIn) {
        isOptIn = optIn;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Date getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Date created_at) {
        this.created_at = created_at;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<User> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<User> participants) {
        this.participants = participants;
    }

    public User getClientAdmin() {
        return clientAdmin;
    }

    public void setClientAdmin(User clientAdmin) {
        this.clientAdmin = clientAdmin;
    }
}
