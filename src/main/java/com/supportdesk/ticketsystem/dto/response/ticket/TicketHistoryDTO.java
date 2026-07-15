package com.supportdesk.ticketsystem.dto.response.ticket;

import com.supportdesk.ticketsystem.model.enums.HistoryType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TicketHistoryDTO {

    private Long id;
    private HistoryType changeType;

    private String oldValue;
    private String newValue;

    private String performedByName;
    private Long performedById;

    private String comment;

    private LocalDateTime createdAt;
}
