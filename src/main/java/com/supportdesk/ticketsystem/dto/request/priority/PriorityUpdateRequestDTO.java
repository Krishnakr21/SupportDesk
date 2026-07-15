package com.supportdesk.ticketsystem.dto.request.priority;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PriorityUpdateRequestDTO {

    @NotBlank(message = "Priority name is required")
    private String name;

    @Min(value = 1, message = "SLA hours must be greater than zero")
    @NotNull(message = "SLA hours required")
    private int slaHours;

    private boolean active;
}
