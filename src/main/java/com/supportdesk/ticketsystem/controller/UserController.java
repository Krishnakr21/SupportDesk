package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.User.CreateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.LoginRequestDTO;
import com.supportdesk.ticketsystem.dto.response.user.LoginResponseDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @Valid @RequestBody CreateUserRequestDTO dto) {

        log.info("Register API called for email: {}", dto.getEmail());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.register(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        log.info("Login API called for email: {}", dto.getEmail());

        return ResponseEntity.ok(userService.login(dto));
    }
}