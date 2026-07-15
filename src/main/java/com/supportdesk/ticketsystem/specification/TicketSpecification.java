package com.supportdesk.ticketsystem.specification;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import org.springframework.data.jpa.domain.Specification;

public class TicketSpecification {

    //filter

    public static Specification<Ticket> build(TicketSearchCriteria c) {

        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            predicates = cb.and(predicates,
                    cb.isFalse(root.get("deleted"))
            );

            /* ================= ROLE-BASED VISIBILITY ================= */

            if ("CUSTOMER".equals(c.getCurrentUserRole())) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("customer").get("id"), c.getCurrentUserId()));
            }

            if ("AGENT".equals(c.getCurrentUserRole())) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("agent").get("id"), c.getCurrentUserId()));
            }

            // ADMIN → no restriction

            /* ================= EXISTING FILTERS ================= */

            if (c.getKeyword() != null && !c.getKeyword().isEmpty()) {
                predicates = cb.and(predicates,
                        cb.or(
                                cb.like(cb.lower(root.get("title")), "%" + c.getKeyword().toLowerCase() + "%"),
                                cb.like(cb.lower(root.get("description")), "%" + c.getKeyword().toLowerCase() + "%")
                        )
                );
            }

            if (c.getStatus() != null && !c.getStatus().isEmpty()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("status"), TicketStatus.valueOf(c.getStatus())));
            }

            if (c.getPriorityId() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("priority").get("id"), c.getPriorityId()));
            }

            if (c.getCategoryId() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("category").get("id"), c.getCategoryId()));
            }

            if (c.getAgentId() != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("agent").get("id"), c.getAgentId()));
            }

            if (c.getStartDate() != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("createdAt"),
                                c.getStartDate().atStartOfDay()));
            }

            if (c.getEndDate() != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("createdAt"),
                                c.getEndDate().atTime(23, 59, 59)));
            }

            return predicates;
        };
    }

}
