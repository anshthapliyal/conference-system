package com.ansh.ConferenceManagementSystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class AdminDTO {
    private String username;
    private List<String> authorities;
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Please send a valid email!")
    private String email;
}
