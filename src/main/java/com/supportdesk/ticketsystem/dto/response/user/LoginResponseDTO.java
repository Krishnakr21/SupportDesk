package com.supportdesk.ticketsystem.dto.response.user;

import com.supportdesk.ticketsystem.model.enums.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponseDTO {
    private String token;
    private long expiresIn;
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
}
