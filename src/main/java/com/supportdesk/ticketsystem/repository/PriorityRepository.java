package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.model.Priority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PriorityRepository extends JpaRepository<Priority, Long> {

    Optional<Priority> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Priority> findByDeletedFalse();

    List<Priority> findByDeletedFalseAndActiveTrue();

}
