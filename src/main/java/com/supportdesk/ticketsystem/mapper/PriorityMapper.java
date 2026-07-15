package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.request.priority.PriorityCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.priority.PriorityUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;
import com.supportdesk.ticketsystem.model.Priority;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PriorityMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "version", ignore = true)
    Priority toEntity(PriorityCreateRequestDTO priorityCreateRequestDTO);

    PriorityResponseDTO toResponse(Priority priority);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(PriorityUpdateRequestDTO priorityUpdateRequestDTO, @MappingTarget Priority priority);
}
