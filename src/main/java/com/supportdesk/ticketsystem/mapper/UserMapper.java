package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.request.User.CreateAgentRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.CreateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.model.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // CUSTOMER REGISTER MAPPING
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "failedAttempts", constant = "0")
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "role",
            expression = "java(com.supportdesk.ticketsystem.model.enums.Role.CUSTOMER)")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    User toEntity(CreateUserRequestDTO dto);

    // ADMIN → CREATE AGENT
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "failedAttempts", constant = "0")
    @Mapping(target = "deleted", constant = "false")
    @Mapping(target = "role",
            expression = "java(com.supportdesk.ticketsystem.model.enums.Role.AGENT)")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    User toAgentEntity(CreateAgentRequestDTO dto);

    // Convert User → UserResponseDTO automatically
    @Mapping(target = "role", expression = "java(user.getRole().name())")
    @Mapping(target = "status", expression = "java(user.getStatus().name())")
    UserResponseDTO toResponse(User user);
}
