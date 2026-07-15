package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.priority.PriorityCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.priority.PriorityUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.PriorityMapper;
import com.supportdesk.ticketsystem.model.Priority;
import com.supportdesk.ticketsystem.repository.PriorityRepository;
import com.supportdesk.ticketsystem.service.PriorityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PriorityServiceImpl implements PriorityService {

    private final PriorityRepository priorityRepository;
    private final PriorityMapper priorityMapper;

    @Override
    public PriorityResponseDTO createPriority(PriorityCreateRequestDTO dto) {

        log.info("Admin creating priority: {}", dto.getName());

        if (priorityRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new BadRequestException("Priority name already exists");
        }

        Priority priority = priorityMapper.toEntity(dto);
        priorityRepository.save(priority);

        return priorityMapper.toResponse(priority);
    }

    @Override
    public PriorityResponseDTO updatePriority(Long id, PriorityUpdateRequestDTO dto) {

        Priority priority = priorityRepository.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Priority not found"));

        // Duplicate name check
        if (!priority.getName().equalsIgnoreCase(dto.getName()) &&
                priorityRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new BadRequestException("Priority name already exists");
        }

        priorityMapper.updateEntity(dto, priority);
        priorityRepository.save(priority);

        return priorityMapper.toResponse(priority);
    }

    @Override
    public List<PriorityResponseDTO> getAllPriorities() {
        return priorityRepository.findByDeletedFalse()
                .stream()
                .map(priorityMapper::toResponse)
                .toList();
    }

    @Override
    public PriorityResponseDTO getPriorityById(Long id) {
        Priority priority = priorityRepository.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Priority not found"));

        return priorityMapper.toResponse(priority);
    }

    @Override
    public void softDeletePriority(Long id) {

        Priority priority = priorityRepository.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Priority not found"));

        priority.setDeleted(true);
        priority.setActive(false);

        log.info("Priority soft deleted with id {}", id);
    }
    @Override
    @Transactional(readOnly = true)
    public List<PriorityResponseDTO> getAllActivePriorities() {
        return priorityRepository.findByDeletedFalseAndActiveTrue()
                .stream()
                .map(priorityMapper::toResponse)
                .toList();
    }

}
