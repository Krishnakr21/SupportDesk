package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.response.user.LoginResponseDTO;
import com.supportdesk.ticketsystem.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoginMapper {

    @Mapping(target = "token", ignore = true)
    @Mapping(target = "expiresIn", ignore = true)
    @Mapping(target = "userId", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "role", source = "role")
    LoginResponseDTO toLoginResponse(User user);
}
