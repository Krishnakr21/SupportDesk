package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.User.CreateAgentRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.CreateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.UpdateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@Slf4j
public class AdminUserController {

    private final UserService userService;

    // 1. Create Agent
    @PostMapping("/create-agent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createAgent(@Valid @RequestBody CreateAgentRequestDTO dto) {
        log.info("Admin API: Creating agent {}", dto.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createAgent(dto));
    }

    // 2. Create Customer
    @PostMapping("/create-customer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createCustomer(@Valid @RequestBody CreateUserRequestDTO dto) {
        log.info("Admin API: Creating customer {}", dto.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createCustomer(dto));
    }

    // 3. Get all users
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAll(@RequestParam(required = false) String role) {
        return ResponseEntity.ok(userService.getAllUsers(role));
    }

    // 4. Get by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // 5. Update user
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateUserRequestDTO dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    // 6. Deactivate
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deactivate(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok("User deactivated successfully");
    }

    // 7. Activate
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> activate(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok("User activated successfully");
    }

    // 8. Soft delete
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.ok("User soft-deleted successfully");
    }

}
