package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.request.category.CategoryCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.category.CategoryUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.category.CategoryResponseDTO;
import com.supportdesk.ticketsystem.model.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "version", ignore = true)
    Category toEntity(CategoryCreateRequestDTO categoryCreateRequestDTO);

    CategoryResponseDTO toResponse(Category category);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(CategoryUpdateRequestDTO categoryUpdateRequestDTO, @MappingTarget Category category);
}
