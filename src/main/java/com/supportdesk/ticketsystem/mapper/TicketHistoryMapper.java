package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.response.ticket.TicketHistoryDTO;
import com.supportdesk.ticketsystem.model.TicketHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TicketHistoryMapper {

    @Mapping(source = "performedBy.id", target = "performedById")
    @Mapping(source = "performedBy.fullName", target = "performedByName")
    @Mapping(source = "createdAt", target = "createdAt")
    TicketHistoryDTO toResponse(TicketHistory ticketHistory);
}
