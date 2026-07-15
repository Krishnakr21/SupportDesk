package com.supportdesk.ticketsystem.dto.request.ticket;

import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class TicketStatusUpdateRequestDTO {

    @NotNull(message = "Status is required")
    private TicketStatus status;

    private String comment;
}
