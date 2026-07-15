package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/user-queries")
@RequiredArgsConstructor
public class AdminUserQueryController {

    private final UserService userService;

    /**
     * ADMIN: Get all ACTIVE agents
     */
    @GetMapping("/agents")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDTO> getActiveAgents() {
        return userService.getAllUsers("AGENT");
    }
}
