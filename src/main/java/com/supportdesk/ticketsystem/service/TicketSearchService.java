package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketSummaryDTO;
import org.springframework.data.domain.Page;

public interface TicketSearchService {
    Page<TicketSummaryDTO> search(TicketSearchCriteria criteria);
}
