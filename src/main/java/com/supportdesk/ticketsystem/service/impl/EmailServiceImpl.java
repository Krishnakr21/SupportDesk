package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @org.springframework.beans.factory.annotation.Value("${spring.mail.username}")
    private String fromEmail;

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            log.error("Email sending failed to {}", to, e);
        }
    }

    @Async("taskExecutor")
    @Override
    public void sendTicketAssignedEmail(String agentEmail, String agentName,
                                        Long ticketId, String ticketTitle) {
        send(
                agentEmail,
                "New Ticket Assigned",
                "Hello " + agentName +
                        "\n\nTicket #" + ticketId +
                        "\nTitle: " + ticketTitle +
                        "\n\nPlease start working on it."
        );
    }

    @Async("taskExecutor")
    @Override
    public void sendTicketResolvedEmail(String customerEmail, String customerName,
                                        Long ticketId, String ticketTitle) {
        send(
                customerEmail,
                "Ticket Resolved",
                "Hello " + customerName +
                        "\n\nYour ticket #" + ticketId +
                        "\nTitle: " + ticketTitle +
                        "\n\nStatus: RESOLVED"
        );
    }
    @Async
    @Override
    public void sendTicketClosedEmail(String customerEmail, String customerName,
                                      Long ticketId, String ticketTitle) {
        send(
                customerEmail,
                "Ticket Closed",
                "Hello " + customerName +
                        "\n\nYour ticket #" + ticketId +
                        "\nTitle: " + ticketTitle +
                        "\n\nStatus: CLOSED"
        );
    }
    @Async
    @Override
    public void sendTicketReopenedEmail(String customerEmail, String customerName,
                                        Long ticketId, String ticketTitle) {
        send(
                customerEmail,
                "Ticket Reopened",
                "Hello " + customerName +
                        "\n\nYour ticket #" + ticketId +
                        "\nTitle: " + ticketTitle +
                        "\n\nStatus: REOPENED by Admin"
        );
    }
}
