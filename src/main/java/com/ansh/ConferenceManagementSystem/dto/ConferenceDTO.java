package com.ansh.ConferenceManagementSystem.dto;

import com.ansh.ConferenceManagementSystem.enums.ConferenceMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConferenceDTO {

    private long id;
    private String title;
    private String description;
    private ConferenceMode mode; // ONLINE, OFFLINE, HYBRID
    private boolean isOptIn;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String clientAdminUsername; // Username of the ClientAdmin to assign

    // Getters and setters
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

    public String getClientAdminUsername() {
        return clientAdminUsername;
    }

    public void setClientAdminUsername(String clientAdminUsername) {
        this.clientAdminUsername = clientAdminUsername;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isOptIn() {
        return isOptIn;
    }

    public void setOptIn(boolean optIn) {
        isOptIn = optIn;
    }
}
