package com.ansh.ConferenceManagementSystem.dto;

import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ClientDTO {
    private Long id;
    private String username;
    private String password;
    private List<String> authorities;

    @NotBlank(message = "Email is required")
    @Email(message = "Please send a valid email!")
    private String email;

}
