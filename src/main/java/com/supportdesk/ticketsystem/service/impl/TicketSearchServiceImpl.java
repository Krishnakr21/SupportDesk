package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketSummaryDTO;
import com.supportdesk.ticketsystem.mapper.TicketMapper;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.service.TicketSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketSearchServiceImpl implements TicketSearchService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;

    @Override
    public Page<TicketSummaryDTO> search(TicketSearchCriteria criteria) {

        // sorting setup
        String[] sortParts = criteria.getSort().split(",");
        String sortField = sortParts[0];
        Sort.Direction direction =
                sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        int page = criteria.getPage() != null ? criteria.getPage() : 0;
        int size = criteria.getSize() != null ? criteria.getSize() : 10;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortField)
        );

        Page<Ticket> tickets =
                ticketRepository.searchWithCorrectCount(criteria, pageable);
        return tickets.map(ticketMapper::toSummary);
    }
}
