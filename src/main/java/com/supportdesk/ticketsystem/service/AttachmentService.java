package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.response.attachment.TicketAttachmentDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {

    TicketAttachmentDTO uploadAttachment(Long ticketId, Long userId, MultipartFile file);

    void deleteAttachment(Long attachmentId, Long userId);

    List<TicketAttachmentDTO> getAttachments(Long ticketId);
}
