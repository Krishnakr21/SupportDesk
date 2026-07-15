package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.exception.custom.UnauthorizedException;
import com.supportdesk.ticketsystem.mapper.UserMapper;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
public class UserInfoController {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        if (currentUser == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        User user = currentUser.getUser();
        return userMapper.toResponse(user);
    }
}
