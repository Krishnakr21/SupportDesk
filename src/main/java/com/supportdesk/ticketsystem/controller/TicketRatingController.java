package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.rating.RatingCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.rating.TicketRatingDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.TicketRatingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets/{ticketId}/rating")
@RequiredArgsConstructor
@Slf4j
public class TicketRatingController {

    private final TicketRatingService ratingService;

    @PostMapping
    public ResponseEntity<TicketRatingDTO> addRating(
            @PathVariable Long ticketId,
            @RequestBody RatingCreateRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long customerId = currentUser.getUser().getId();
        return ResponseEntity.ok(ratingService.addRating(ticketId, customerId, dto));
    }

    @GetMapping
    public ResponseEntity<TicketRatingDTO> getRating(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ratingService.getRating(ticketId));
    }
}
