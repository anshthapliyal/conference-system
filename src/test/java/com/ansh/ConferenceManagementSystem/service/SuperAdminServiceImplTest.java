package com.ansh.ConferenceManagementSystem.service;

import com.ansh.ConferenceManagementSystem.dto.AdminDTO;
import com.ansh.ConferenceManagementSystem.entity.Authority;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.repository.AuthorityRepository;
import com.ansh.ConferenceManagementSystem.repository.UserRepository;
import jakarta.inject.Singleton;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;
import java.util.stream.Collectors;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.ALL_SUPER_ADMIN_ACCESS;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.AdditionalMatchers.and;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SuperAdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private SuperAdminServiceImpl superAdminService;

    private User admin;
    private User admin1;
    private Authority adminAuthority;
    private AdminDTO adminDTO;
    private AdminDTO adminDTO1;

    @BeforeEach
    public void setup(){
        adminAuthority = Authority.builder()
                .id(2)
                .name("ROLE_ADMIN")
                .build();

        admin = User.builder()
                .id(1L)
                .username("adminUser")
                .email("admin@example.com")
                .build();

        admin1 = User.builder()
                .id(2L)
                .username("adminUser1")
                .email("admin1@example.com")
                .authorities(Set.of(new Authority(ALL_SUPER_ADMIN_ACCESS)))
                .password("adminUser1")
                .build();

        adminDTO = AdminDTO.builder()
                .username("adminUser")
                .email("admin@example.com")
                .authorities(List.of("ALL_SUPER_ADMIN_ACCESS"))
                .build();

        adminDTO1 = AdminDTO.builder()
                .username("adminUser1")
                .email("admin1@example.com")
                .build();
    }

    @Test
    @Order(1)
    void testSaveAdmin_AuthorityExists() {
        adminDTO.setPassword("plainPass");
        adminDTO.setAuthorities(List.of("ROLE_USER"));

        Authority userAuthority = Authority.builder().name("ROLE_USER").build();

        when(authorityRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userAuthority));
        when(authorityRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminAuthority));
        when(userRepository.save(any(User.class))).thenReturn(admin);
        when(modelMapper.map(any(User.class), eq(AdminDTO.class))).thenReturn(adminDTO);

        AdminDTO result = superAdminService.saveAdmin(adminDTO);

        assertEquals(adminDTO.getUsername(), result.getUsername());
        verify(emailService).sendEmail(eq("admin@example.com"), contains("Welcome Aboard Admin"), contains("Username: adminUser"));
    }

    @Test
    @Order(2)
    void testSaveAdmin_AdminAuthorityDoesNotExist() {
        adminDTO.setPassword("pass123");
        adminDTO.setAuthorities(List.of("ROLE_USER"));

        Authority userAuthority = Authority.builder().name("ROLE_USER").build();
        Authority savedAdminAuthority = Authority.builder().name("ROLE_ADMIN").build();

        when(authorityRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userAuthority));
        when(authorityRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.empty());
        when(authorityRepository.save(any(Authority.class))).thenReturn(savedAdminAuthority);
//        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenReturn(admin);
        when(modelMapper.map(any(User.class), eq(AdminDTO.class))).thenReturn(adminDTO);

        AdminDTO result = superAdminService.saveAdmin(adminDTO);

        assertEquals("adminUser", result.getUsername());
        verify(authorityRepository).save(argThat(a -> a.getName().equals("ROLE_ADMIN")));
    }

    @Test
    @Order(3)
    void testSaveAdmin_EmailContainsOriginalPassword() {
        adminDTO.setPassword("tempPass123");
        adminDTO.setAuthorities(List.of());

        when(authorityRepository.findByName("ROLE_ADMIN")).thenReturn(Optional.of(adminAuthority));
//        when(passwordEncoder.encode("tempPass123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(admin);
        when(modelMapper.map(any(User.class), eq(AdminDTO.class))).thenReturn(adminDTO);

        superAdminService.saveAdmin(adminDTO);

        verify(emailService).sendEmail(
                eq("admin@example.com"),
                contains("Welcome Aboard Admin"),
                and(
                        contains("Username: adminUser"),
                        contains("Password: tempPass123")
                )
        );
    }

    @Test
    @Order(4)
    void getAdmins() {
        List<User> admins = new ArrayList<>();
        admins.addAll(List.of(admin, admin1));

        //Stubbing
        given(userRepository.findAllAdmins()).willReturn(admins);
        given(modelMapper.map(admin, AdminDTO.class)).willReturn(adminDTO);
        given(modelMapper.map(admin1, AdminDTO.class)).willReturn(adminDTO1);

        //Act
        List<AdminDTO> result = superAdminService.getAdmins();

        //Assert
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(List.class);
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.get(0).getUsername()).isEqualTo("adminUser");
        assertThat(result.get(1).getUsername()).isEqualTo("adminUser1");

        //Verification
        verify(userRepository, times(1)).findAllAdmins();
        verify(modelMapper, times(2)).map(any(User.class), eq(AdminDTO.class));
    }

    @Test
    @Order(5)
    void deleteAdminByUsername_deleteAdmin_whenAdminExists() {
        admin.setAuthorities(Set.of(adminAuthority));

        // Stubbing
        given(userRepository.findByUsername("adminUser")).willReturn(admin);
        // Act
        superAdminService.deleteAdminByUsername("adminUser");
        // Assert/Verify
        verify(userRepository, times(1)).delete(admin);
    }


    @Test
    @Order(6)
    void deleteAdminByUsername_deleteAdmin_exceptionWhenUserNotAdmin() {
        //New Authority
        Authority userAuthority = Authority.builder()
                .id(3)
                .name("ROLE_CANDIDATE")
                .build();

        admin.setAuthorities(Set.of(userAuthority));
        //Stubbing
        given(userRepository.findByUsername(admin.getUsername())).willReturn(admin);

        // Act & Assert
        assertThatThrownBy(() -> superAdminService.deleteAdminByUsername("adminUser"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User is not an admin: adminUser");

        // delete never called
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    @Order(7)
    void deleteAdminByUsername_deleteAdmin_exceptionWhenUserNotExists() {

        // Arrange
        given(userRepository.findByUsername("adminUser")).willReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> superAdminService.deleteAdminByUsername("adminUser"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Admin not found with username: adminUser");
    }

    @Test
    @Order(8)
    void getAdminByUsername_adminFound() {
        //Stubbing
        given(userRepository.findByUsername("adminUser")).willReturn(admin);
        given(modelMapper.map(any(User.class),eq(AdminDTO.class))).willReturn(adminDTO);
        //act
        AdminDTO adminDto = superAdminService.getAdminByUsername("adminUser");
        //Assert
        assertThat(adminDto.getUsername()).isEqualTo("adminUser");
        //verify
        verify(userRepository, times(1)).findByUsername(anyString());

    }

    @Test
    @Order(9)
    void getAdminByUsername_adminNotFound() {
        //Stubbing
        given(userRepository.findByUsername("adminUser")).willReturn(null);
//        given(modelMapper.map(any(User.class),eq(AdminDTO.class))).willReturn(adminDTO);

        //Assert and Act
        assertThatThrownBy(()-> superAdminService.getAdminByUsername("adminUser"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Admin not found: adminUser");

        verify(userRepository, times(1)).findByUsername("adminUser");

    }

    @Test
    @Order(10)
    void updateAdmin_adminFound() {
        //Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);
        given(userRepository.save(any(User.class))).willReturn(admin1);

        adminDTO.setUsername("updatedUser");
        adminDTO.setEmail("updated@example.com");
        adminDTO.setPassword("newpass123");

        given(modelMapper.map(any(User.class),eq(AdminDTO.class))).willReturn(adminDTO);

        //Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        //assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("updatedUser");
        assertThat(result.getEmail()).isEqualTo("updated@example.com");

        //verify
        verify(userRepository, times(1)).save(admin1);
        verify(emailService, times(1)).sendEmail(
                eq("updated@example.com"),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(11)
    void updateAdmin_adminNotFound() {
        //Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(null);

        //Act and Assert
        assertThatThrownBy(()->superAdminService.updateAdmin("adminUser1", adminDTO))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("Admin not found: adminUser1");
    }

    @Test
    @Order(12)
    void updateAdmin_noUpdatesGiven() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        // AdminDTO has the same fields as the existing admin (No updates)
        adminDTO.setUsername(admin1.getUsername());
        adminDTO.setEmail(admin1.getEmail());
        adminDTO.setPassword(admin1.getPassword());
        List<String> authorityNames = admin1.getAuthorities().stream()
                .map(Authority::getName)
                .collect(Collectors.toList());
        adminDTO.setAuthorities(authorityNames);
        // Act & Assert
        assertThatThrownBy(() -> superAdminService.updateAdmin("adminUser1", adminDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("No updates given!");
    }

    @Test
    @Order(13)
    void updateAdmin_onlyUsernameUpdated() {
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("newAdminUser");
        adminDTO.setEmail(admin1.getEmail()); // unchanged
        adminDTO.setPassword(admin1.getPassword()); // unchanged

        //Stubbing
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq(admin1.getEmail()),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(14)
    void updateAdmin_usernameIsNull() {
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername(null);
        adminDTO.setEmail("updated@example.com");
        adminDTO.setPassword(null);

        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("updated@example.com"),
                contains("Updates For Admin"),
                contains("New Email")
        );
    }

    @Test
    @Order(15)
    void updateAdmin_usernameIsSame() {
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("adminUser1");
        adminDTO.setEmail("updated@example.com");
        adminDTO.setPassword(null);

        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        assertThat(result).isNotNull();
        verify(emailService).sendEmail(
                eq("updated@example.com"),
                contains("Updates For Admin"),
                contains("New Email")
        );
    }



    @Test
    @Order(16)
    void updateAdmin_onlyEmailUpdated() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);
        adminDTO.setUsername(null); // Not changing username
        adminDTO.setEmail("newemail@example.com");
        adminDTO.setPassword(null); // Not changing password

        //Stubbing
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(adminDTO.getEmail());
        verify(emailService, times(1)).sendEmail(
                eq("newemail@example.com"),
                contains("Updates For Admin"),
                contains("New Email")
        );
    }

    @Test
    @Order(17)
    void updateAdmin_emailIsNull() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);
        adminDTO.setUsername("newAdminUser");
        adminDTO.setEmail(null);
        adminDTO.setPassword(null);

        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // When
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Then
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin1@example.com"), // toEmail falls back to existing
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(18)
    void updateAdmin_emailIsSame() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);
        adminDTO.setUsername("newAdminUser");
        adminDTO.setEmail("admin1@example.com");
        adminDTO.setPassword(null);

        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // When
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Then
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin1@example.com"), // toEmail falls back to existing
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(19)
    void updateAdmin_onlyPasswordUpdated() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername(null);
        adminDTO.setEmail(null);
        adminDTO.setPassword("newpassword123");
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isEqualTo(adminDTO.getPassword());
        verify(emailService, times(1)).sendEmail(
                eq(admin1.getEmail()),
                contains("Updates For Admin"),
                contains("New Password")
        );
    }

    @Test
    @Order(20)
    void updateAdmin_passwordIsNull() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("newAdminUser"); //Updates username
        adminDTO.setEmail(null);
        adminDTO.setPassword(null);
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin1@example.com"),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(21)
    void updateAdmin_passwordIsSame() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("newAdminUser"); //Updates username
        adminDTO.setEmail(null);
        adminDTO.setPassword("adminUser1"); //Same Password
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin1@example.com"),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(22)
    void updateAdmin_onlyAuthoritiesUpdated() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        String authorities = "READ_ADMIN";

        adminDTO.setUsername(null);
        adminDTO.setEmail(null);
        adminDTO.setPassword(null);
        adminDTO.setAuthorities(List.of(authorities));
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isEqualTo(adminDTO.getPassword());

        //verify
        verify(emailService, times(1)).sendEmail(
                eq(admin1.getEmail()),
                contains("Updates For Admin"),
                contains("New Privileges")
        );
    }
    @Test
    @Order(23)
    void updateAdmin_authoritiesIsNull() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("newAdminUser"); //Updates username
        adminDTO.setEmail(null);
        adminDTO.setPassword(null);
        adminDTO.setAuthorities(null);
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin1@example.com"),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }

    @Test
    @Order(24)
    void updateAdmin_authoritiesIsSame() {
        // Stubbing
        given(userRepository.findByUsername("adminUser1")).willReturn(admin1);

        adminDTO.setUsername("newAdminUser"); //Updates username
        adminDTO.setPassword(null);
        adminDTO.setAuthorities(List.of("ALL_SUPER_ADMIN_ACCESS")); //Same Authorities
        given(userRepository.save(any(User.class))).willReturn(admin1);
        given(modelMapper.map(any(User.class), eq(AdminDTO.class))).willReturn(adminDTO);

        // Act
        AdminDTO result = superAdminService.updateAdmin("adminUser1", adminDTO);

        // Assert
        assertThat(result).isNotNull();
        verify(emailService, times(1)).sendEmail(
                eq("admin@example.com"),
                contains("Updates For Admin"),
                contains("New Username")
        );
    }
}