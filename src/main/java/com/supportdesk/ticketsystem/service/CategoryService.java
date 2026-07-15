package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.category.CategoryCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.category.CategoryUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.category.CategoryResponseDTO;

import java.util.List;

public interface CategoryService {

    CategoryResponseDTO createCategory(CategoryCreateRequestDTO dto);

    CategoryResponseDTO updateCategory(Long id, CategoryUpdateRequestDTO dto);

    List<CategoryResponseDTO> getAllCategories();

    List<CategoryResponseDTO> getAllActiveCategories();

    CategoryResponseDTO getCategoryById(Long id);

    void deleteCategory(Long id);

}
