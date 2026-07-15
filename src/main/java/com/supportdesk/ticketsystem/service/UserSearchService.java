package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.User.UserSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import org.springframework.data.domain.Page;

public interface UserSearchService {
    Page<UserResponseDTO> search(UserSearchCriteria criteria);
}
