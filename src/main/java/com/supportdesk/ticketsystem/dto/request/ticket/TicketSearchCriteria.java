package com.supportdesk.ticketsystem.dto.request.ticket;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class TicketSearchCriteria {

    private String keyword;
    private Long priorityId;
    private Long categoryId;
    private Long agentId;
    private String status;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Integer page;
    private Integer size;
    private String sort = "createdAt,desc";

    private Long currentUserId;
    private String currentUserRole;
}
