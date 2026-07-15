package com.supportdesk.ticketsystem.service;

public interface EmailService {

    void sendTicketAssignedEmail(
            String agentEmail,
            String agentName,
            Long ticketId,
            String ticketTitle
    );

    void sendTicketResolvedEmail(
            String customerEmail,
            String customerName,
            Long ticketId,
            String ticketTitle
    );

    void sendTicketClosedEmail(
            String customerEmail,
            String customerName,
            Long ticketId,
            String ticketTitle
    );

    void sendTicketReopenedEmail(
            String customerEmail,
            String customerName,
            Long ticketId,
            String ticketTitle
    );
}
