package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends
        JpaRepository<Ticket, Long>,
        JpaSpecificationExecutor<Ticket>,
        TicketRepositoryCustom {


    List<Ticket> findByCustomerIdAndDeletedFalse(Long customerId);

    List<Ticket> findByAgentIdAndDeletedFalse(Long agentId);

    List<Ticket> findByStatusAndDeletedFalse(TicketStatus status);

    Page<Ticket> findByDeletedFalse(Pageable pageable);

    Page<Ticket> findByStatusAndDeletedFalse(TicketStatus status, Pageable pageable);

    Page<Ticket> findByTitleContainingIgnoreCaseAndDeletedFalse(String keyword, Pageable pageable);

    @Query("""
            SELECT t FROM Ticket t
            LEFT JOIN FETCH t.customer
            LEFT JOIN FETCH t.agent
            LEFT JOIN FETCH t.priority
            LEFT JOIN FETCH t.category
            LEFT JOIN FETCH t.comments c
            LEFT JOIN FETCH t.attachments a
            LEFT JOIN FETCH t.history h
            LEFT JOIN FETCH t.rating r
            WHERE t.id = :id
            """)
    Optional<Ticket> findDetailById(@Param("id") Long id);

    @Query("""
            SELECT t FROM Ticket t
            LEFT JOIN FETCH t.priority
            LEFT JOIN FETCH t.category
            LEFT JOIN FETCH t.customer
            LEFT JOIN FETCH t.agent
            """)
    Page<Ticket> findAllWithAssociations(Pageable pageable);

    // -------- DASHBOARD COUNTS --------
    long countByStatus(TicketStatus status);               // ADMIN
    long countByAgentIsNull();                             // ADMIN

    long countByAgent_Id(Long agentId);                    // AGENT
    long countByAgent_IdAndStatus(Long agentId, TicketStatus status);

    long countByCustomer_Id(Long customerId);              // CUSTOMER
    long countByCustomer_IdAndStatus(Long customerId, TicketStatus status);

    @Query("""
    SELECT DISTINCT t FROM Ticket t
    LEFT JOIN FETCH t.customer
    LEFT JOIN FETCH t.agent
    LEFT JOIN FETCH t.priority
    LEFT JOIN FETCH t.category
    WHERE t.deleted = false
""")
    List<Ticket> findAllForExport();


}


