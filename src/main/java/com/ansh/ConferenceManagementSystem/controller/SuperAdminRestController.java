package com.ansh.ConferenceManagementSystem.controller;

import com.ansh.ConferenceManagementSystem.dto.AdminDTO;
import com.ansh.ConferenceManagementSystem.entity.User;
import com.ansh.ConferenceManagementSystem.service.SuperAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ansh.ConferenceManagementSystem.constants.AuthorityConstant.*;

@RestController
@RequestMapping("/superadmin")
public class SuperAdminRestController {

    private final SuperAdminService superAdminService;

    @Autowired
    public SuperAdminRestController(SuperAdminService superAdminService) {
        this.superAdminService = superAdminService;
    }

    @Operation(summary = "Create a admin", description = "This endpoint creates the user as admin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/admin")
    @PreAuthorize("hasRole('"+SUPER_ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_SUPER_ADMIN_ACCESS+"','"+ADD_ADMIN+"')")
    public ResponseEntity<AdminDTO> addAdmin(@RequestBody AdminDTO admin) {
        AdminDTO savedAdmin = superAdminService.saveAdmin(admin);
        return ResponseEntity.ok(savedAdmin);
    }


    @Operation(summary = "Read all admins", description = "This endpoint reads all admins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully created"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/admin")
    @PreAuthorize("hasRole('"+SUPER_ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_SUPER_ADMIN_ACCESS+"','"+VIEW_ADMIN+"')")
    public ResponseEntity<List<AdminDTO>> getAllAdmins() {
        List<AdminDTO> admins = superAdminService.getAdmins();
        return ResponseEntity.ok(admins);
    }

    @GetMapping("/admin/{username}")
    @PreAuthorize("hasRole('"+SUPER_ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_SUPER_ADMIN_ACCESS+"','"+VIEW_ADMIN+"')")
    public ResponseEntity<AdminDTO> getAdmin(@PathVariable String username) {
        AdminDTO adminDTO = superAdminService.getAdminByUsername(username);
        return ResponseEntity.ok(adminDTO);
    }

    @DeleteMapping("/admin/{username}")
    @PreAuthorize("hasRole('"+SUPER_ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_SUPER_ADMIN_ACCESS+"','"+DELETE_ADMIN+"')")
    public String deleteAdmin(@PathVariable String username) {
        superAdminService.deleteAdminByUsername(username);
        return "Admin deleted successfully: " + username;
    }
    @Async
    @PatchMapping("/admin/{username}")
    @PreAuthorize("hasRole('"+SUPER_ADMIN+"') " +
            "and hasAnyAuthority('"+ALL_SUPER_ADMIN_ACCESS+"','"+UPDATE_ADMIN+"')")
    public AdminDTO updateAdmin(@PathVariable String username, @RequestBody AdminDTO adminDTO){
        return superAdminService.updateAdmin(username, adminDTO);
    }
}