package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.category.CategoryCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.category.CategoryUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.category.CategoryResponseDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.CategoryMapper;
import com.supportdesk.ticketsystem.model.Category;
import com.supportdesk.ticketsystem.repository.CategoryRepository;
import com.supportdesk.ticketsystem.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryResponseDTO createCategory(CategoryCreateRequestDTO dto) {

        log.info("Admin creating category: {}", dto.getName());

        if (categoryRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new BadRequestException("Category name already exists");
        }

        Category category = categoryMapper.toEntity(dto);
        categoryRepository.save(category);

        return categoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponseDTO updateCategory(Long id, CategoryUpdateRequestDTO dto) {

        log.info("Admin updating category ID {}", id);

        Category category = categoryRepository.findById(id)
                .filter(cat -> !cat.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Prevent duplicate names
        if (!category.getName().equalsIgnoreCase(dto.getName()) &&
                categoryRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new BadRequestException("Category name already exists");
        }

        categoryMapper.updateEntity(dto, category);
        categoryRepository.save(category);

        return categoryMapper.toResponse(category);
    }

    @Override
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findByDeletedFalse()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public CategoryResponseDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .filter(cat -> !cat.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        return categoryMapper.toResponse(category);
    }

    @Override
    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .filter(cat -> !cat.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setDeleted(true);
        category.setActive(false);

        log.info("Category soft-deleted: {}", id);
    }
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllActiveCategories() {
        return categoryRepository.findByDeletedFalseAndActiveTrue()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

}
