package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketSummaryDTO;
import com.supportdesk.ticketsystem.model.Ticket;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        uses = {
                UserMapper.class,
                CategoryMapper.class,
                PriorityMapper.class,
                CommentMapper.class,
                AttachmentMapper.class,
                RatingMapper.class,
                TicketHistoryMapper.class
        }
)
public interface TicketMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "priority", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "slaDeadline", ignore = true)
    @Mapping(target = "closedAt", ignore = true)
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Ticket toEntity(TicketCreateRequestDTO ticketCreateRequestDTO);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "priority", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "agent", ignore = true)
    @Mapping(target = "slaDeadline", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "closedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(TicketUpdateRequestDTO ticketUpdateRequestDTO, @MappingTarget Ticket ticket);

    @Mapping(target = "priorityName", source = "priority.name")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "customerName", source = "customer.fullName")
    @Mapping(target = "agentName", source = "agent.fullName")
    TicketSummaryDTO toSummary(Ticket ticket);

    @Mapping(target = "comments", source = "comments")
    @Mapping(target = "attachments", source = "attachments")
    @Mapping(target = "history", source = "history")
    @Mapping(target = "rating", source = "rating")
    TicketDetailDTO toDetail(Ticket ticket);


}
