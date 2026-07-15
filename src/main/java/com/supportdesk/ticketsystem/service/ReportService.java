package com.supportdesk.ticketsystem.service;

import jakarta.servlet.http.HttpServletResponse;

public interface ReportService {
    void exportTicketsCsv(HttpServletResponse response);
}
