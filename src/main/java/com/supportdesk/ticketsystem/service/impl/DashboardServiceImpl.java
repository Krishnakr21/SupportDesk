package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.response.dashboard.DashboardSummaryDTO;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final TicketRepository ticketRepository;

    @Override
    public DashboardSummaryDTO getDashboardSummary(Long userId, String role) {

        log.info("Loading dashboard summary for user {} role {}", userId, role);

        DashboardSummaryDTO.DashboardSummaryDTOBuilder builder =
                DashboardSummaryDTO.builder();

        // ================= ADMIN =================
        if ("ADMIN".equals(role)) {

            long open = ticketRepository.countByStatus(TicketStatus.OPEN);
            long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
            long resolved = ticketRepository.countByStatus(TicketStatus.RESOLVED);
            long closed = ticketRepository.countByStatus(TicketStatus.CLOSED);

            builder
                    .totalTickets(open + inProgress + resolved + closed)
                    .openTickets(open)
                    .inProgressTickets(inProgress)
                    .resolvedTickets(resolved)
                    .closedTickets(closed)
                    .unassignedTickets(ticketRepository.countByAgentIsNull());
        }

        // ================= AGENT =================
        if ("AGENT".equals(role)) {

            builder
                    .myAssignedTickets(ticketRepository.countByAgent_Id(userId))
                    .openTickets(ticketRepository.countByAgent_IdAndStatus(userId, TicketStatus.OPEN))
                    .inProgressTickets(ticketRepository.countByAgent_IdAndStatus(userId, TicketStatus.IN_PROGRESS))
                    .resolvedTickets(ticketRepository.countByAgent_IdAndStatus(userId, TicketStatus.RESOLVED));
        }

        // ================= CUSTOMER =================
        if ("CUSTOMER".equals(role)) {

            builder
                    .myCreatedTickets(ticketRepository.countByCustomer_Id(userId))
                    .openTickets(ticketRepository.countByCustomer_IdAndStatus(userId, TicketStatus.OPEN))
                    .resolvedTickets(ticketRepository.countByCustomer_IdAndStatus(userId, TicketStatus.RESOLVED))
                    .closedTickets(ticketRepository.countByCustomer_IdAndStatus(userId, TicketStatus.CLOSED));
        }

        return builder
                .slaBreachedTickets(0) // phase-2
                .build();
    }
}