package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.response.dashboard.DashboardSummaryDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryDTO> getSummary(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        String role = currentUser.getUser().getRole().name();

        return ResponseEntity.ok(
                dashboardService.getDashboardSummary(userId, role)
        );
    }
}
