package com.supportdesk.ticketsystem.dto.response.attachment;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

public class TicketAttachmentDTO {

    private Long id;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long fileSize;

    private String uploadedByName;
    private Long uploadedById;

    private LocalDateTime createdAt;
}
