package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.response.comment.TicketCommentDTO;
import com.supportdesk.ticketsystem.model.TicketComment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "commentedById", source = "commentedBy.id")
    @Mapping(target = "commentedByName", source = "commentedBy.fullName")
    @Mapping(source = "commentedBy.role", target = "commentedByRole")
    TicketCommentDTO toResponse(TicketComment ticketComment);
}
