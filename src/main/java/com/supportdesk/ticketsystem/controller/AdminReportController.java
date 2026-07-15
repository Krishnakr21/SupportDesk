package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportTickets(HttpServletResponse response) {
        reportService.exportTicketsCsv(response);
    }
}
