package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.User.UserSearchCriteria;
import com.supportdesk.ticketsystem.dto.response.user.UserResponseDTO;
import com.supportdesk.ticketsystem.mapper.UserMapper;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.service.UserSearchService;
import com.supportdesk.ticketsystem.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSearchServiceImpl implements UserSearchService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public Page<UserResponseDTO> search(UserSearchCriteria criteria) {

        String[] sortParts = criteria.getSort().split(",");
        String sortField = sortParts[0];

        Sort.Direction direction =
                sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                criteria.getPage(),
                criteria.getSize(),
                Sort.by(direction, sortField)
        );

        Page<User> users =
                userRepository.findAll(
                        UserSpecification.build(criteria),
                        pageable
                );

        return users.map(userMapper::toResponse);
    }
}
