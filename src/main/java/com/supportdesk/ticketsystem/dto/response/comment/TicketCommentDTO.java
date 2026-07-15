package com.supportdesk.ticketsystem.dto.response.comment;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

public class TicketCommentDTO {
    private Long id;
    private String commentText;

    private String commentedByName;
    private Long commentedById;
    private String commentedByRole;

    private LocalDateTime createdAt;
}
