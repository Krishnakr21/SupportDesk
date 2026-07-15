package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.model.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TicketRepositoryCustom {
    Page<Ticket> searchWithCorrectCount(
            TicketSearchCriteria criteria,
            Pageable pageable
    );
}
