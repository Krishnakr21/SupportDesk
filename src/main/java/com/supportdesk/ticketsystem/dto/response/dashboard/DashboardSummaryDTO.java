package com.supportdesk.ticketsystem.dto.response.dashboard;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardSummaryDTO {

    private long totalTickets;

    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;

    private long unassignedTickets;

    // Role specific
    private long myAssignedTickets;   // AGENT
    private long myCreatedTickets;    // CUSTOMER

    // Optional / phase-2
    private long slaBreachedTickets;
}
