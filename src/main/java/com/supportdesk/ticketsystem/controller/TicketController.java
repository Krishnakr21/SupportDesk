package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketStatusUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {

    private final TicketService ticketService;

    /**
     * Step 1 — Create Ticket (Admin, Agent, Customer)
     */
    @PostMapping
    @Operation(summary = "Create a new ticket")
    public ResponseEntity<TicketDetailDTO> createTicket(
            @Valid @RequestBody TicketCreateRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        log.info("[USER {}] Creating new ticket", userId);

        TicketDetailDTO response = ticketService.createTicket(dto, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Step 3 — Update Status (workflow enforced at service layer)
     */
    @PutMapping("/{ticketId}/status")
    @Operation(summary = "Update ticket status based on workflow rules")
    public ResponseEntity<TicketDetailDTO> updateStatus(
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketStatusUpdateRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        log.info("[USER {}] Updating status for Ticket {}", userId, ticketId);

        TicketDetailDTO updated = ticketService.updateStatus(ticketId, dto, userId);

        return ResponseEntity.ok(updated);
    }

    /**
     * Step 4 — Update Ticket (Admin + Customer ONLY)
     * Agent editing is removed to avoid workflow conflicts.
     */
    @PutMapping(value = "/{ticketId}", consumes = "application/json")
    @Operation(summary = "Update ticket fields (Admin + Customer only)")
    public ResponseEntity<TicketDetailDTO> updateTicket(
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketUpdateRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        log.info("[USER {}] Updating ticket {} (JSON)", userId, ticketId);

        TicketDetailDTO updated = ticketService.updateTicket(ticketId, dto, userId);

        return ResponseEntity.ok(updated);
    }


    @PutMapping(value = "/{ticketId}/attachments", consumes = "multipart/form-data")
    @Operation(summary = "Update ticket including attachments")
    public ResponseEntity<TicketDetailDTO> updateTicketMultipart(
            @PathVariable Long ticketId,
            @Valid @ModelAttribute TicketUpdateRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        log.info("[USER {}] Updating ticket {} (MULTIPART)", userId, ticketId);

        TicketDetailDTO updated = ticketService.updateTicket(ticketId, dto, userId);

        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketDetailDTO> getTicketDetail(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        return ResponseEntity.ok(ticketService.getTicketDetail(ticketId, userId));
    }

}
