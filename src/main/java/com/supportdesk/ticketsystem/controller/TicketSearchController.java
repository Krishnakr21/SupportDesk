package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketSummaryDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.TicketSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketSearchController {

    private final TicketSearchService searchService;

    @GetMapping("/search")
    public Page<TicketSummaryDTO> search(
            @ModelAttribute TicketSearchCriteria criteria,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {

        // Inject logged-in user context
        criteria.setCurrentUserId(currentUser.getUser().getId());
        criteria.setCurrentUserRole(currentUser.getUser().getRole().name());

        return searchService.search(criteria);
    }
}
