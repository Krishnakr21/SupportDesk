package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.User.CreateAgentRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.CreateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.LoginRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.UpdateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.response.user.LoginResponseDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;

import java.util.List;

public interface UserService {

    // Public: Customer self-registration
    UserResponseDTO register(CreateUserRequestDTO createUserRequestDTO);

    // Public: Login
    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);

    // Admin: Create Agent
    UserResponseDTO createAgent(CreateAgentRequestDTO createAgentRequestDTO);

    // Admin: Create Customer
    UserResponseDTO createCustomer(CreateUserRequestDTO dto);

    // Admin: Get all users (optional filter by role)
    List<UserResponseDTO> getAllUsers(String role);

    // Admin: Get single user
    UserResponseDTO getUserById(Long id);

    // Admin: Update user
    UserResponseDTO updateUser(Long id, UpdateUserRequestDTO dto);

    // Admin: Activate
    void activateUser(Long id);

    // Admin: Deactivate
    void deactivateUser(Long id);

    // Admin: Soft delete
    void softDeleteUser(Long id);
}
