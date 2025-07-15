package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.CandidateConferenceDTO;
import com.ansh.ConferenceManagementSystem.dto.CandidateDTO;
import com.ansh.ConferenceManagementSystem.dto.ClientDTO;
import com.ansh.ConferenceManagementSystem.dto.ConferenceDTO;
import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.CandidateConference;
import com.ansh.ConferenceManagementSystem.entity.Conference;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.enums.ConferenceMode;
import com.ansh.ConferenceManagementSystem.enums.RoleType;
import com.ansh.ConferenceManagementSystem.exception.ResourceNotFoundException;
import com.ansh.ConferenceManagementSystem.repository.AuthorityRepository;
import com.ansh.ConferenceManagementSystem.repository.CandidateConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.ConferenceRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private CandidateConferenceRepository candidateConferenceRepository;

    @Mock
    private ConferenceRepository conferenceRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private Authentication auth;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private AdminServiceImpl adminService;

    private User candidate;
    private User candidate1;
    private CandidateDTO candidateDTO;
    private CandidateDTO candidateDTO1;
    private ClientDTO clientDTO;
    private User client;
    private Conference conference;
    private User admin;
    private ConferenceDTO conferenceDTO;

    @BeforeEach
    public void setup(){
        candidateDTO = CandidateDTO.builder()
                .id(1l)
                .username("candidateUser")
                .password("candidateUser")
                .email("candidateUser@example.com")
                .build();

        candidateDTO1 = CandidateDTO.builder()
                .id(2l)
                .username("candidateUser1")
                .password("candidateUser1")
                .email("candidateUser1@example.com")
                .build();

        clientDTO = ClientDTO.builder()
                .id(1l)
                .username("clientUser")
                .password("clientUser")
                .email("clientUser@example.com")
                .build();

        candidate = User.builder()
                .id(1L)
                .username("candidateUser")
                .email("candidateUser@example.com")
                .authorities(Set.of(new Authority(CANDIDATE)))
                .password("candidateUser")
                .build();

        candidate1 = User.builder()
                .id(2L)
                .username("candidate1")
                .email("candidate1@example.com")
                .authorities(Set.of(new Authority(CANDIDATE)))
                .password("candidate1")
                .build();
        client = User.builder()
                .id(3L)
                .username("client")
                .email("client@example.com")
                .authorities((Set.of(new Authority(CLIENT_ADMIN))))
                .password("client")
                .build();
        conference = Conference.builder()
                .isOptIn(true)
                .title("TechConf")
                .description("Future of Tech")
                .mode(ConferenceMode.ONLINE)
                .startTime(LocalDateTime.of(2025, 5, 20, 10, 0))
                .endTime(LocalDateTime.of(2025, 5, 20, 17, 0))
                .clientAdmin(client)
                .build();

        admin = User.builder()
                .id(1L)
                .username("adminUser")
                .email("admin@example.com")
                .build();

        conferenceDTO = ConferenceDTO.builder()
                .clientAdminUsername("clientAdmin")
                .title("Spring Boot Conf")
                .description("Spring Magic")
                .mode(ConferenceMode.ONLINE)
                .isOptIn(true)
                .startTime(LocalDateTime.of(2025, 5, 20, 10, 0))
                .endTime(LocalDateTime.of(2025, 5, 20, 18, 0))
                .build();
    }
    @Test
    @Order(1)
    void addCandidate_SuccessfullyAddsCandidate() {
        // Arrange
        User candidateUser = new User();
        candidateUser.setUsername(candidateDTO.getUsername());
        candidateUser.setPassword(candidateDTO.getPassword());
        candidateUser.setEmail(candidateDTO.getEmail());
        Authority roleCandidateAuthority = new Authority(RoleType.ROLE_CANDIDATE.name());
        candidateUser.setAuthorities(Set.of(roleCandidateAuthority));

        //Stubbing
        when(modelMapper.map(candidateDTO, User.class)).thenReturn(candidateUser);
        when(authorityRepository.findByName(RoleType.ROLE_CANDIDATE.name()))
                .thenReturn(Optional.of(roleCandidateAuthority));
        when(userRepository.save(any(User.class))).thenReturn(candidateUser);
        when(modelMapper.map(candidateUser, CandidateDTO.class)).thenReturn(candidateDTO);

        // Act
        CandidateDTO result = adminService.addCandidate(candidateDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(candidateDTO.getUsername());
        assertThat(result.getEmail()).isEqualTo(candidateDTO.getEmail());

        verify(authorityRepository, times(1)).findByName(RoleType.ROLE_CANDIDATE.name());
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendEmail(
                eq(candidateDTO.getEmail()),
                contains("Welcome Aboard Candidate"),
                contains("Username: " + candidateDTO.getUsername())
        );
    }

    @Test
    @Order(2)
    void addCandidate_CreatesNewAuthorityIfNotExists() {
        // Arrange
        String customAuthority = "REQUEST_CONFERENCE";
        candidateDTO.setAuthorities(List.of(customAuthority));

        User candidateUser = new User();
        candidateUser.setUsername(candidateDTO.getUsername());
        candidateUser.setPassword(candidateDTO.getPassword());
        candidateUser.setEmail(candidateDTO.getEmail());

        Authority newAuthority = new Authority(customAuthority);
        Authority roleCandidateAuthority = new Authority(RoleType.ROLE_CANDIDATE.name());

        // Stubbing
        when(modelMapper.map(candidateDTO, User.class)).thenReturn(candidateUser);
        when(authorityRepository.findByName(customAuthority)).thenReturn(Optional.empty());
        when(authorityRepository.save(any(Authority.class))).thenReturn(newAuthority);
        when(authorityRepository.findByName(RoleType.ROLE_CANDIDATE.name())).thenReturn(Optional.of(roleCandidateAuthority));
        when(userRepository.save(any(User.class))).thenReturn(candidateUser);
        when(modelMapper.map(candidateUser, CandidateDTO.class)).thenReturn(candidateDTO);

        // Act
        CandidateDTO result = adminService.addCandidate(candidateDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(authorityRepository, times(1)).save(argThat(auth -> auth.getName().equals(customAuthority)));
    }

    @Test
    @Order(3)
    void addClientAdmin_SuccessfullyAddsCandidate() {
        // Arrange
        User clientUser = new User();
        clientUser.setUsername(clientDTO.getUsername());
        clientUser.setPassword(clientDTO.getPassword());
        clientUser.setEmail(clientDTO.getEmail());
        Authority roleClientAuthority = new Authority(RoleType.ROLE_CLIENTADMIN.name());
        clientUser.setAuthorities(Set.of(roleClientAuthority));

        // Stubbing
        when(modelMapper.map(clientDTO, User.class)).thenReturn(clientUser);
        when(authorityRepository.findByName(RoleType.ROLE_CLIENTADMIN.name()))
                .thenReturn(Optional.of(roleClientAuthority));
        when(userRepository.save(any(User.class))).thenReturn(clientUser);
        when(modelMapper.map(clientUser, ClientDTO.class)).thenReturn(clientDTO);

        // Act
        ClientDTO result = adminService.addClientAdmin(clientDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(clientDTO.getUsername());
        assertThat(result.getEmail()).isEqualTo(clientDTO.getEmail());

        verify(authorityRepository, times(1)).findByName(RoleType.ROLE_CLIENTADMIN.name());
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendEmail(
                eq(clientDTO.getEmail()),
                contains("Welcome Aboard Client Admin"),
                contains("Username: " + clientDTO.getUsername())
        );
    }

    @Test
    @Order(4)
    void addClientAdmin_CreatesNewAuthorityIfNotExists() {
        // Arrange
        String customAuthority = "MANAGE_TRACKS";
        clientDTO.setAuthorities(List.of(customAuthority));

        User clientUser = new User();
        clientUser.setUsername(clientDTO.getUsername());
        clientUser.setPassword(clientDTO.getPassword());
        clientUser.setEmail(clientDTO.getEmail());

        Authority newAuthority = new Authority(customAuthority);
        Authority roleClientAuthority = new Authority(RoleType.ROLE_CLIENTADMIN.name());

        // Stubbing
        when(modelMapper.map(clientDTO, User.class)).thenReturn(clientUser);
        when(authorityRepository.findByName(customAuthority)).thenReturn(Optional.empty());
        when(authorityRepository.save(any(Authority.class))).thenReturn(newAuthority);
        when(authorityRepository.findByName(RoleType.ROLE_CLIENTADMIN.name()))
                .thenReturn(Optional.of(roleClientAuthority));
        when(userRepository.save(any(User.class))).thenReturn(clientUser);
        when(modelMapper.map(clientUser, ClientDTO.class)).thenReturn(clientDTO);

        // Act
        ClientDTO result = adminService.addClientAdmin(clientDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(authorityRepository, times(1)).save(argThat(auth -> auth.getName().equals(customAuthority)));
    }

    @Test
    @Order(5)
    void getAllCandidates() {
        List<User> candidates = new ArrayList<>();
        candidates.addAll(List.of(candidate, candidate1));

        //Stubbing
        given(userRepository.findAllCandidates(RoleType.ROLE_CANDIDATE.name()))
                .willReturn(candidates);
        given(modelMapper.map(candidate, CandidateDTO.class)).willReturn(candidateDTO);
        given(modelMapper.map(candidate1, CandidateDTO.class)).willReturn(candidateDTO1);

        //Act
        List<CandidateDTO> result = adminService.getAllCandidates();

        //Assert
        AssertionsForClassTypes.assertThat(result).isNotNull();
        AssertionsForClassTypes.assertThat(result).isInstanceOf(List.class);
        AssertionsForClassTypes.assertThat(result.size()).isEqualTo(2);
        AssertionsForClassTypes.assertThat(result.get(0).getUsername()).isEqualTo("candidateUser");
        AssertionsForClassTypes.assertThat(result.get(1).getUsername()).isEqualTo("candidateUser1");

        //Verification
        verify(userRepository, times(1)).findAllCandidates(RoleType.ROLE_CANDIDATE.name());
        verify(modelMapper, times(2)).map(any(User.class), eq(CandidateDTO.class));
    }

    @Test
    @Order(6)
    void getCandidateById_AdminFound() {
        // Arrange
        Long candidateId = candidate.getId();
        when(userRepository.findById(candidateId)).thenReturn(Optional.of(candidate));
        when(modelMapper.map(candidate, CandidateDTO.class)).thenReturn(candidateDTO);

        // Act
        CandidateDTO result = adminService.getCandidateById(candidateId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(candidateDTO.getId());
        assertThat(result.getUsername()).isEqualTo(candidateDTO.getUsername());

        verify(userRepository, times(1)).findById(candidateId);
        verify(modelMapper, times(1)).map(candidate, CandidateDTO.class);
    }

    @Test
    @Order(7)
    void getCandidateById_AdminNotFound() {
        // Arrange
        Long invalidId = 999L;
        when(userRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            adminService.getCandidateById(invalidId);
        });

        assertThat(exception.getMessage()).isEqualTo("Candidate not found with ID: " + invalidId);
        verify(userRepository, times(1)).findById(invalidId);
        verify(modelMapper, never()).map(any(), eq(CandidateDTO.class));
    }

    @Test
    @Order(8)
    void updateCandidate_noUpdatesGiven() {
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate1));

        candidateDTO.setUsername(candidate1.getUsername());
        candidateDTO.setEmail(candidate1.getEmail());
        candidateDTO.setPassword(candidate1.getPassword());
        candidateDTO.setAuthorities(candidate1.getAuthorities().stream()
                .map(Authority::getName)
                .collect(Collectors.toList()));

        assertThatThrownBy(() -> adminService.updateCandidate(1L, candidateDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No updates given!");
    }
    @Test
    @Order(9)
    void updateCandidate_onlyUsernameUpdated() {
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate1));

        candidateDTO.setUsername("newCandidateUser");
        candidateDTO.setEmail(candidate1.getEmail());
        candidateDTO.setPassword(candidate1.getPassword());

        given(userRepository.save(any(User.class))).willReturn(candidate1);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate1.getEmail()),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }
    @Test
    @Order(10)
    void updateCandidate_onlyEmailUpdated() {
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate1));

        candidateDTO.setUsername(null);
        candidateDTO.setEmail("newemail@example.com");
        candidateDTO.setPassword(null);

        given(userRepository.save(any(User.class))).willReturn(candidate1);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("newemail@example.com"),
                contains("Updates For Candidate"),
                contains("New Email")
        );
    }
    @Test
    @Order(11)
    void updateCandidate_onlyPasswordUpdated() {
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate1));

        candidateDTO.setUsername(null);
        candidateDTO.setEmail(null);
        candidateDTO.setPassword("newPassword123");

        given(userRepository.save(any(User.class))).willReturn(candidate1);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate1.getEmail()),
                contains("Updates For Candidate"),
                contains("New Password")
        );
    }
    @Test
    @Order(12)
    void updateCandidate_onlyAuthoritiesUpdated() {
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate1));

        candidateDTO.setUsername(null);
        candidateDTO.setEmail(null);
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(List.of("ROLE_CLIENTADMIN")); // new role

        given(userRepository.save(any(User.class))).willReturn(candidate1);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate1.getEmail()),
                contains("Updates For Candidate"),
                contains("New Privileges")
        );
    }
    @Test
    @Order(13)
    void updateCandidate_usernameIsNull() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));
        candidateDTO.setUsername(null); // Not updating username
        candidateDTO.setEmail("updated@example.com"); // New email
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("updated@example.com"),
                contains("Updates For Candidate"),
                contains("New Email")
        );
    }
    @Test
    @Order(14)
    void updateCandidate_emailIsNull() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));
        candidateDTO.setUsername("newUsername");
        candidateDTO.setEmail(null); // No update
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("candidateUser@example.com"), // falls back to old email
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }
    @Test
    @Order(15)
    void updateCandidate_passwordIsNull() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));
        candidateDTO.setUsername("newUsername");
        candidateDTO.setEmail(null);
        candidateDTO.setPassword(null); // No update
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("candidateUser@example.com"),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }
    @Test
    @Order(16)
    void updateCandidate_authoritiesIsNull() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));
        candidateDTO.setUsername("newUsername");
        candidateDTO.setEmail(null);
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(null); // No update

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("candidateUser@example.com"),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }
    @Test
    @Order(17)
    void updateCandidate_usernameIsSame() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));

        candidateDTO.setUsername(candidate.getUsername()); // Same username
        candidateDTO.setEmail("updated@example.com"); // Only email changes
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("updated@example.com"),
                contains("Updates For Candidate"),
                contains("New Email")
        );
    }
    @Test
    @Order(18)
    void updateCandidate_emailIsSame() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));

        candidateDTO.setUsername("newUsername"); // Only username changes
        candidateDTO.setEmail(candidate.getEmail()); // Same email
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate.getEmail()),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }
    @Test
    @Order(19)
    void updateCandidate_passwordIsSame() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));

        candidateDTO.setUsername("newUsername"); // Only username changes
        candidateDTO.setEmail(null);
        candidateDTO.setPassword("candidate1"); // Same password as existing
        candidateDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate.getEmail()),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }

    @Test
    @Order(20)
    void updateCandidate_authoritiesIsSame() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(candidate));

        candidateDTO.setUsername("newUsername"); // Only username changes
        candidateDTO.setEmail(null);
        candidateDTO.setPassword(null);
        candidateDTO.setAuthorities(candidate.getAuthorities().stream()
                .map(Authority::getName)
                .collect(Collectors.toList())); // Same authorities

        given(userRepository.save(any(User.class))).willReturn(candidate);
        given(modelMapper.map(any(User.class), eq(CandidateDTO.class))).willReturn(candidateDTO);

        // when
        CandidateDTO result = adminService.updateCandidate(1L, candidateDTO);

        // then
        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(candidate.getEmail()),
                contains("Updates For Candidate"),
                contains("New Username")
        );
    }

    @Test
    @Order(21)
    void updateClientAdmin_NoUpdatesGiven() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(client));

        clientDTO.setUsername(client.getUsername());  // Same username
        clientDTO.setEmail(client.getEmail());        // Same email
        clientDTO.setPassword(client.getPassword());  // Same password
        clientDTO.setAuthorities(
                client.getAuthorities().stream()
                        .map(Authority::getName)
                        .collect(Collectors.toList())         // Same authorities
        );

        // when + then
        assertThatThrownBy(() -> adminService.updateClientAdmin(1L, clientDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No updates given!");
    }

    @Test
    @Order(22)
    void updateClientAdmin_onlyUsernameUpdated() {
        // given (stubbing)
        given(userRepository.findById(1L)).willReturn(Optional.of(client));
        given(userRepository.save(any(User.class))).willReturn(client);
        given(modelMapper.map(any(User.class), eq(ClientDTO.class))).willReturn(clientDTO);

        String updatedUsername = "newClientUsername";
        clientDTO.setUsername(updatedUsername);
        clientDTO.setEmail(null);
        clientDTO.setPassword(null);
        //clientDTO.setAuthorities(null);

        // when
        ClientDTO updated = adminService.updateClientAdmin(1L, clientDTO);

        // then
        assertThat(updated.getUsername()).isEqualTo(updatedUsername);
        verify(emailService).sendEmail(
                eq(client.getEmail()),
                contains("Updates For Client Admin"),
                contains("New Username: " + updatedUsername)
        );

    }
    @Test
    @Order(23)
    void updateClientAdmin_usernameIsNull() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(client));
        clientDTO.setUsername(null);
        clientDTO.setEmail("newemail@example.com"); // to trigger update
        clientDTO.setPassword(null);
        //clientDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(client);
        given(modelMapper.map(any(User.class), eq(ClientDTO.class))).willReturn(clientDTO);
        // when
        ClientDTO updated = adminService.updateClientAdmin(1L, clientDTO);

        // then
        assertThat(updated).isNotNull(); // Unchanged
        verify(emailService).sendEmail(
                eq("newemail@example.com"),
                contains("Updates For Client Admin"),
                contains("New Email: newemail@example.com")
        );

    }
    @Test
    @Order(24)
    void updateClientAdmin_usernameIsSame() {
        // given
        given(userRepository.findById(1L)).willReturn(Optional.of(client));
        clientDTO.setUsername(client.getUsername()); // same as existing
        clientDTO.setEmail("anotheremail@example.com"); // to trigger update
        clientDTO.setPassword(null);
        clientDTO.setAuthorities(null);

        given(userRepository.save(any(User.class))).willReturn(client);
        given(modelMapper.map(any(User.class), eq(ClientDTO.class))).willReturn(clientDTO);

        // when
        ClientDTO updated = adminService.updateClientAdmin(1L, clientDTO);

        // then
        assertThat(updated.getUsername()).isEqualTo(client.getUsername()); // remains same
        verify(emailService).sendEmail(
                eq("anotheremail@example.com"),
                contains("Updates For Client Admin"),
                contains("New Email: anotheremail@example.com")
        );

    }

    @Test
    @Order(25)
    void deleteCandidate_whenCandidateExists() {
        // Stubbing
        given(userRepository.findById(1L)).willReturn(Optional.ofNullable(candidate));
        // Act
        adminService.deleteCandidate(1l);
        // Assert/Verify
        verify(userRepository, times(1)).delete(candidate);
    }

    @Test
    @Order(25)
    void deleteCandidate_whenCandidateNotExists() {
        // Given
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> adminService.deleteCandidate(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Candidate not found with ID: 1");

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    @Order(26)
    void getAllConferenceApprovals_shouldReturnAllApprovals() {
        // Given - mock CandidateConference entities
        CandidateConference cc1 = new CandidateConference();
        cc1.setId(1L);

        CandidateConference cc2 = new CandidateConference();
        cc2.setId(2L);

        List<CandidateConference> mockList = List.of(cc1, cc2);

        CandidateConferenceDTO candidateConferenceDTO1 = CandidateConferenceDTO.builder().id(1L).build();
        CandidateConferenceDTO candidateConferenceDTO2 = CandidateConferenceDTO.builder().id(2L).build();

        given(candidateConferenceRepository.findAll()).willReturn(mockList);
        given(modelMapper.map(cc1, CandidateConferenceDTO.class)).willReturn(candidateConferenceDTO1);
        given(modelMapper.map(cc2, CandidateConferenceDTO.class)).willReturn(candidateConferenceDTO2);

        // When
        List<CandidateConferenceDTO> result = adminService.getAllConferenceApprovals();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);

        verify(candidateConferenceRepository).findAll();
        verify(modelMapper).map(cc1, CandidateConferenceDTO.class);
        verify(modelMapper).map(cc2, CandidateConferenceDTO.class);
    }

    @Test
    @Order(26)
    void approveCandidateForConference_shouldThrowException_whenCandidateNotFound() {
        given(userRepository.findByUsername("candidateUser")).willReturn(null);

        assertThatThrownBy(() -> adminService.approveCandidateForConference("candidateUser", 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Candidate not found with username: candidateUser");

        verify(userRepository, never()).save(any());
        verify(candidateConferenceRepository, never()).save(any());
    }

    @Test
    @Order(27)
    void approveCandidateForConference_shouldThrowException_whenConferenceNotFound() {
        given(userRepository.findByUsername("candidateUser")).willReturn(candidate);
        given(conferenceRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.approveCandidateForConference("candidateUser", 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Conference not found with ID: 1");
    }

    @Test
    @Order(28)
    void approveCandidateForConference_shouldThrowException_whenNotOptInConference() {
        conference.setIsOptIn(false); // Not opt-in
        given(userRepository.findByUsername("candidateUser")).willReturn(candidate);
        given(conferenceRepository.findById(1L)).willReturn(Optional.of(conference));

        assertThatThrownBy(() -> adminService.approveCandidateForConference("candidateUser", 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("This is not an opt-in conference.");
    }

    @Test
    @Order(29)
    void approveCandidateForConference_shouldThrowException_whenApprovalNotFound() {
        conference.setIsOptIn(true);

        given(userRepository.findByUsername("candidateUser")).willReturn(candidate);
        given(conferenceRepository.findById(1L)).willReturn(Optional.of(conference));
        given(candidateConferenceRepository.findByCandidateAndConference(candidate, conference))
                .willReturn(Optional.empty());

        assertThatThrownBy(() -> adminService.approveCandidateForConference("candidateUser", 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("No approval request found for this candidate and conference.");
    }

    @Test
    @Order(30)
    void approveCandidateForConference_shouldThrowException_whenAlreadyApproved() {
        conference.setIsOptIn(true);
        CandidateConference cc = new CandidateConference();
        cc.setApproved(true); // Already approved

        given(userRepository.findByUsername("candidateUser")).willReturn(candidate);
        given(conferenceRepository.findById(1L)).willReturn(Optional.of(conference));
        given(candidateConferenceRepository.findByCandidateAndConference(candidate, conference))
                .willReturn(Optional.of(cc));

        assertThatThrownBy(() -> adminService.approveCandidateForConference("candidateUser", 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Candidate already approved for this conference.");
    }

    @Test
    @Order(31)
    void approveCandidateForConference_shouldApproveSuccessfully() {

        when(auth.getName()).thenReturn("adminUser");
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        CandidateConference candidateConference = new CandidateConference();
        candidateConference.setApproved(false);
        candidate.setConferences(new HashSet<>());

        // Stubbing
        given(userRepository.findByUsername("candidateUser")).willReturn(candidate);
        given(conferenceRepository.findById(1L)).willReturn(Optional.of(conference));
        given(candidateConferenceRepository.findByCandidateAndConference(candidate, conference))
                .willReturn(Optional.of(candidateConference));
        given(userRepository.findByUsername("adminUser")).willReturn(admin);

        // Act
        adminService.approveCandidateForConference("candidateUser", 1L);

        // Assert
        assertThat(candidateConference.isApproved()).isTrue();
        assertThat(candidateConference.getAdmin()).isEqualTo(admin);
        assertThat(candidate.getConferences()).contains(conference);

        verify(userRepository).save(candidate);
        verify(candidateConferenceRepository).save(candidateConference);
        verify(emailService).sendEmail(eq("candidateUser@example.com"), anyString(), contains("TechConf"));
    }


    @Test
    @Order(32)
    void createConference_shouldThrowException_whenClientAdminNotFound() {
        conferenceDTO.setClientAdminUsername("notFoundUser");

        given(userRepository.findByUsername("notFoundUser")).willReturn(null);

        assertThatThrownBy(() -> adminService.createConference(conferenceDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ClientAdmin with username 'notFoundUser' not found");

        verify(conferenceRepository, never()).save(any());
    }

    @Test
    @Order(33)
    void createConference_shouldThrowException_whenUserIsNotClientAdmin() {
        Authority nonClientAdminRole = Authority.builder().name("ROLE_CANDIDATE").build();
        User user = User.builder()
                .username("testUser")
                .authorities(Set.of(nonClientAdminRole))
                .build();

        ConferenceDTO dto = ConferenceDTO.builder()
                .clientAdminUsername("testUser")
                .build();

        given(userRepository.findByUsername("testUser")).willReturn(user);

        assertThatThrownBy(() -> adminService.createConference(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User 'testUser' is not a ClientAdmin");

        verify(conferenceRepository, never()).save(any());
    }

    @Test
    @Order(34)
    void createConference_shouldThrowException_whenStartTimeAfterEndTime() {
        Authority clientAdminRole = Authority.builder().name("ROLE_CLIENTADMIN").build();
        User clientAdmin = User.builder()
                .username("clientAdmin")
                .authorities(Set.of(clientAdminRole))
                .build();

        conferenceDTO.setClientAdminUsername("clientAdmin");
        conferenceDTO.setStartTime(LocalDateTime.of(2025, 5, 20, 10, 0));
        conferenceDTO.setEndTime(LocalDateTime.of(2025, 5, 19, 10, 0));

        given(userRepository.findByUsername("clientAdmin")).willReturn(clientAdmin);

        assertThatThrownBy(() -> adminService.createConference(conferenceDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start time must be before end time");

        verify(conferenceRepository, never()).save(any());
    }
    @Test
    @Order(35)
    void createConference_shouldCreateSuccessfully() {
        Authority clientAdminRole = Authority.builder().name("ROLE_CLIENTADMIN").build();
        User clientAdmin = User.builder()
                .username("clientAdmin")
                .email("client@admin.com")
                .authorities(Set.of(clientAdminRole))
                .build();

        ConferenceDTO dto = ConferenceDTO.builder()
                .clientAdminUsername("clientAdmin")
                .title("Spring Boot Conf")
                .description("Spring Magic")
                .mode(ConferenceMode.ONLINE)
                .isOptIn(true)
                .startTime(LocalDateTime.of(2025, 5, 20, 10, 0))
                .endTime(LocalDateTime.of(2025, 5, 20, 18, 0))
                .build();

        given(userRepository.findByUsername("clientAdmin")).willReturn(clientAdmin);

        // Act
        adminService.createConference(dto);

        // Assert
        verify(conferenceRepository).save(any(Conference.class));
        verify(emailService).sendEmail(eq("client@admin.com"), contains("Welcome Aboard"), contains("Spring Boot Conf"));
    }

    @Test
    void getSingleClient() {
    }

    @Test
    void getAllClients() {
    }

    @Test
    void deleteClientAdmin() {
    }

    @Test
    void getAllConferences() {
    }
}