package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketStatusUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;

public interface TicketService {

    /**
     * Step 1 — Create Ticket
     * Anyone: Admin, Agent, Customer can create a ticket.
     * Default status = OPEN
     * SLA deadline = now + priority.slaHours
     */
    TicketDetailDTO createTicket(TicketCreateRequestDTO dto, Long loggedInUserId);

    TicketDetailDTO assignTicket(Long ticketId, Long agentId, Long adminId);

    TicketDetailDTO updateStatus(Long ticketId, TicketStatusUpdateRequestDTO dto, Long userId);

    TicketDetailDTO updateTicket(Long ticketId, TicketUpdateRequestDTO dto, Long userId);

    TicketDetailDTO updateAgentDescription(Long ticketId, String description, Long userId);

    TicketDetailDTO getTicketDetail(Long ticketId, Long userId);

    TicketDetailDTO cloneTicket(Long ticketId, Long adminId);
}

