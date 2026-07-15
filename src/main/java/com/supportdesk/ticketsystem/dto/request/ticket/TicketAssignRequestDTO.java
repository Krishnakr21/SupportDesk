package com.supportdesk.ticketsystem.dto.request.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class TicketAssignRequestDTO {
    @NotNull(message = "Agent ID is required")
    private Long agentId;
}
