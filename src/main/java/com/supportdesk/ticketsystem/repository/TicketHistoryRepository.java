package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.model.TicketHistory;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    @QueryHints(@QueryHint(name = "org.hibernate.fetchSize", value = "50"))
    List<TicketHistory> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
