package com.supportdesk.ticketsystem.dto.response.priority;

import lombok.Builder;
import lombok.Data;

@Data
@Builder

public class PriorityResponseDTO {

    private Long id;
    private String name;
    private Integer slaHours;
    private boolean active;
}
