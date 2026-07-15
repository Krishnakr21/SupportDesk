package com.supportdesk.ticketsystem.dto.response.ticket;

import com.supportdesk.ticketsystem.dto.response.attachment.TicketAttachmentDTO;
import com.supportdesk.ticketsystem.dto.response.category.CategoryResponseDTO;
import com.supportdesk.ticketsystem.dto.response.comment.TicketCommentDTO;
import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;
import com.supportdesk.ticketsystem.dto.response.rating.TicketRatingDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TicketDetailDTO {

    private Long id;
    private String title;
    private String description;

    private TicketStatus status;

    private PriorityResponseDTO priority;
    private CategoryResponseDTO category;

    private UserResponseDTO customer;
    private UserResponseDTO agent; // null if not assigned

    private LocalDateTime slaDeadline;
    private LocalDateTime closedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<TicketCommentDTO> comments;
    private List<TicketAttachmentDTO> attachments;

    private TicketRatingDTO rating;

    private List<TicketHistoryDTO> history;
}
