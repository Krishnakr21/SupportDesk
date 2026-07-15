package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.response.dashboard.DashboardSummaryDTO;

public interface DashboardService {
    DashboardSummaryDTO getDashboardSummary(Long userId, String role);
}
