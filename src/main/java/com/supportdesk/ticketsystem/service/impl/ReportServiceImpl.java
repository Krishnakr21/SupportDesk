package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final TicketRepository ticketRepository;

    @Override
    public void exportTicketsCsv(HttpServletResponse response) {

        String fileName = "tickets-report-" + LocalDate.now() + ".csv";

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=" + fileName
        );

        try (PrintWriter writer = response.getWriter()) {

            writer.println(
                    "ID,Title,Status,Priority,Category,Customer,Agent,Cloned From Ticket ID,Created At"
            );

            List<Ticket> tickets = ticketRepository.findAllForExport();

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (Ticket t : tickets) {
                String clonedFromTicketId = t.getHistory() == null
                        ? ""
                        : t.getHistory().stream()
                        .filter(h -> h.getChangeType().name().equals("CLONED_FROM_TICKET"))
                        .map(h -> h.getOldValue())
                        .findFirst()
                        .orElse("");
                writer.printf(
                        "%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                        t.getId(),
                        safe(t.getTitle()),
                        t.getStatus(),
                        safe(t.getPriority() != null ? t.getPriority().getName() : ""),
                        safe(t.getCategory() != null ? t.getCategory().getName() : ""),
                        safe(t.getCustomer() != null ? t.getCustomer().getFullName() : ""),
                        safe(t.getAgent() != null ? t.getAgent().getFullName() : "UNASSIGNED"),
                        safe(clonedFromTicketId), // ⭐ ORIGINAL TICKET ID
                        t.getCreatedAt() != null ? t.getCreatedAt().format(formatter) : ""
                );
            }


        } catch (Exception e) {
            log.error("CSV export failed", e);
            throw new RuntimeException("Failed to export CSV");
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.replace("\"", "\"\"");
    }
}
