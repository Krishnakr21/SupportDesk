package com.supportdesk.ticketsystem.repository;

import com.supportdesk.ticketsystem.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);
    List<Category> findByDeletedFalse();
    List<Category> findByDeletedFalseAndActiveTrue();

}
