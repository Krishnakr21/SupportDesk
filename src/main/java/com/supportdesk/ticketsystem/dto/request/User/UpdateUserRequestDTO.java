package com.supportdesk.ticketsystem.dto.request.User;

import com.supportdesk.ticketsystem.model.enums.Role;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateUserRequestDTO {

    private String fullName;

    private Role role;

    private Boolean active;
}
