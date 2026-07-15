package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketSearchCriteria;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.specification.TicketSpecification;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TicketRepositoryImpl implements TicketRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<Ticket> searchWithCorrectCount(
            TicketSearchCriteria criteria,
            Pageable pageable
    ) {

        CriteriaBuilder cb = em.getCriteriaBuilder();

        /* ================= DATA QUERY ================= */
        CriteriaQuery<Ticket> cq = cb.createQuery(Ticket.class);
        Root<Ticket> root = cq.from(Ticket.class);
        cq.distinct(true);

        Predicate predicate =
                TicketSpecification.build(criteria).toPredicate(root, cq, cb);

        cq.where(predicate);
        cq.orderBy(QueryUtils.toOrders(pageable.getSort(), root, cb));

        TypedQuery<Ticket> query = em.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<Ticket> resultList = query.getResultList();

        /* ================= COUNT QUERY (FIX) ================= */
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Ticket> countRoot = countQuery.from(Ticket.class);

        Predicate countPredicate =
                TicketSpecification.build(criteria).toPredicate(countRoot, countQuery, cb);

        countQuery.select(cb.countDistinct(countRoot.get("id")));

        countQuery.where(countPredicate);

        Long total = em.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(resultList, pageable, total);
    }
}
