package com.supportdesk.ticketsystem.dto.request.ticket;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgentDescriptionUpdateDTO {
    @NotBlank
    private String description;
}
