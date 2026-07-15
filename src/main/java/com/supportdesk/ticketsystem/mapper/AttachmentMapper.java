package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.response.attachment.TicketAttachmentDTO;
import com.supportdesk.ticketsystem.model.TicketAttachment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttachmentMapper {

    @Mapping(target = "uploadedById", source = "uploadedBy.id")
    @Mapping(target = "uploadedByName", source = "uploadedBy.fullName")
    TicketAttachmentDTO toResponse(TicketAttachment ticketAttachment);
}
