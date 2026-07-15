package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.User.CreateAgentRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.CreateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.LoginRequestDTO;
import com.supportdesk.ticketsystem.dto.request.User.UpdateUserRequestDTO;
import com.supportdesk.ticketsystem.dto.response.user.LoginResponseDTO;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.LoginMapper;
import com.supportdesk.ticketsystem.mapper.UserMapper;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.UserStatus;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.security.JwtTokenProvider;
import com.supportdesk.ticketsystem.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final LoginMapper loginMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    // ----------------------------------------
    // CUSTOMER SELF-REGISTRATION
    // ----------------------------------------
    @Transactional
    @Override
    public UserResponseDTO register(CreateUserRequestDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        log.info("Registering customer: {}", dto.getEmail());

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    // ----------------------------------------
    // LOGIN (READ-ONLY)
    // ----------------------------------------
    @Override
    public LoginResponseDTO login(LoginRequestDTO dto) {

        log.info("Login attempt: {}", dto.getEmail());

        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("User is not active");
        }

        String token = jwtTokenProvider.generateToken(user);
        LoginResponseDTO response = loginMapper.toLoginResponse(user);

        response.setToken(token);
        response.setExpiresIn(jwtTokenProvider.getExpirationMs());

        return response;
    }

    // ----------------------------------------
    // ADMIN → CREATE AGENT
    // ----------------------------------------
    @Transactional
    @Override
    public UserResponseDTO createAgent(CreateAgentRequestDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        log.info("Admin creating agent: {}", dto.getEmail());

        User agent = userMapper.toAgentEntity(dto);
        agent.setPassword(passwordEncoder.encode(dto.getPassword()));
        agent.setStatus(UserStatus.ACTIVE);

        userRepository.save(agent);

        return userMapper.toResponse(agent);
    }

    // ----------------------------------------
    // ADMIN → CREATE CUSTOMER
    // ----------------------------------------
    @Transactional
    @Override
    public UserResponseDTO createCustomer(CreateUserRequestDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        log.info("Admin creating customer: {}", dto.getEmail());

        User customer = userMapper.toEntity(dto);
        customer.setPassword(passwordEncoder.encode(dto.getPassword()));
        customer.setStatus(UserStatus.ACTIVE);

        userRepository.save(customer);

        return userMapper.toResponse(customer);
    }

    // ----------------------------------------
    // ADMIN → GET ALL USERS
    // ----------------------------------------
    @Override
    public List<UserResponseDTO> getAllUsers(String role) {

        log.info("Fetching users (role filter = {})", role);

        List<User> users;

        if (role == null || role.isBlank()) {
            users = userRepository.findAll();
        } else {
            Role r = Role.valueOf(role.toUpperCase());
            users = userRepository.findByRole(r);
        }

        return users.stream()
                .filter(u -> !u.isDeleted())
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ----------------------------------------
    // ADMIN → GET USER BY ID
    // ----------------------------------------
    @Override
    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .filter(u -> !u.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return userMapper.toResponse(user);
    }


    // ----------------------------------------
    // ADMIN → UPDATE USER
    // ----------------------------------------
    @Transactional
    @Override
    public UserResponseDTO updateUser(Long id, UpdateUserRequestDTO dto) {

        log.info("Admin updating user {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (dto.getFullName() != null)
            user.setFullName(dto.getFullName());

        if (dto.getRole() != null)
            user.setRole(dto.getRole());

        if (dto.getActive() != null)
            user.setStatus(dto.getActive() ? UserStatus.ACTIVE : UserStatus.INACTIVE);
        userRepository.save(user);

        return userMapper.toResponse(user);
    }

    // ----------------------------------------
    // ADMIN → ACTIVATE USER
    // ----------------------------------------
    @Transactional
    @Override
    public void activateUser(Long id) {

        log.info("Activating user {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setStatus(UserStatus.ACTIVE);
    }

    // ----------------------------------------
    // ADMIN → DEACTIVATE USER
    // ----------------------------------------
    @Transactional
    @Override
    public void deactivateUser(Long id) {

        log.info("Deactivating user {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setStatus(UserStatus.INACTIVE);
    }

    // ----------------------------------------
    // ADMIN → SOFT DELETE USER
    // ----------------------------------------
    @Transactional
    @Override
    public void softDeleteUser(Long id) {

        log.info("Soft deleting user {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setDeleted(true);
    }
}
