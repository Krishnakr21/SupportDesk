package com.supportdesk.ticketsystem.dto.response.rating;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder

public class TicketRatingDTO {
    private Integer rating;
    private String feedbackText;
    private LocalDateTime createdAt;

    private Long customerId;
    private String customerName;
}
