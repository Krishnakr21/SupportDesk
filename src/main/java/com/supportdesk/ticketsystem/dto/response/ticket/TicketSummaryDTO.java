package com.supportdesk.ticketsystem.dto.response.ticket;

import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

public class TicketSummaryDTO {

    private Long id;
    private String title;
    private TicketStatus status;

    private String priorityName;
    private String categoryName;

    private String customerName;
    private String agentName; //it returns null if unassigned

    private LocalDateTime createdAt;
}


