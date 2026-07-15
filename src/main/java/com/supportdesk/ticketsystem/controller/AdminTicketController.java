package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketAssignRequestDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;
import com.supportdesk.ticketsystem.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/tickets")
@RequiredArgsConstructor
@Slf4j
public class AdminTicketController {

    private final TicketService ticketService;

    @PutMapping("/{ticketId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketDetailDTO> assignTicket(
            @PathVariable Long ticketId,
            @RequestBody TicketAssignRequestDTO dto,
            @RequestAttribute("userId") Long adminId) {

        log.info("Admin {} assigning ticket {} to agent {}", adminId, ticketId, dto.getAgentId());

        return ResponseEntity.ok(ticketService.assignTicket(ticketId, dto.getAgentId(), adminId));
    }
    @PostMapping("/{ticketId}/clone")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TicketDetailDTO> cloneTicket(
            @PathVariable Long ticketId,
            @RequestAttribute("userId") Long adminId) {

        log.info("Admin {} cloning ticket {}", adminId, ticketId);

        TicketDetailDTO clonedTicket =
                ticketService.cloneTicket(ticketId, adminId);

        return ResponseEntity.status(201).body(clonedTicket);
    }
}

