package com.ansh.ConferenceManagementSystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CandidateDTO {
    private Long id;
    private String username;
    private String password;
    private List<String> authorities;

    @NotBlank(message = "Email is required")
    @Email(message = "Please send a valid email!")
    private String email;

}
