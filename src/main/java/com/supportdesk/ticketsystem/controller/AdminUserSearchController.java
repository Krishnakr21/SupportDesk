package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.User.UserSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.service.UserSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserSearchController {

    private final UserSearchService searchService;

    @GetMapping("/search")
    public Page<UserResponseDTO> search(UserSearchCriteria criteria) {
        return searchService.search(criteria);
    }
}
