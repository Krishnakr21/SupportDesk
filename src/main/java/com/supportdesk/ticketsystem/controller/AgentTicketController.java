package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.ticket.AgentDescriptionUpdateDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent/tickets")
@RequiredArgsConstructor
@Slf4j
public class AgentTicketController {

    private final TicketService ticketService;

    @PutMapping("/{ticketId}/description")
    public ResponseEntity<TicketDetailDTO> updateDescription(
            @PathVariable Long ticketId,
            @Valid @RequestBody AgentDescriptionUpdateDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        log.info("Agent updating ticket description. Ticket={}, Agent={}", ticketId, userId);

        TicketDetailDTO updated = ticketService.updateAgentDescription(ticketId, dto.getDescription(), userId);

        return ResponseEntity.ok(updated);
    }
}
