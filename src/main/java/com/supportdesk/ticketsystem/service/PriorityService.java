package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.priority.PriorityCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.priority.PriorityUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;

import java.util.List;

public interface PriorityService {

    PriorityResponseDTO createPriority(PriorityCreateRequestDTO dto);

    PriorityResponseDTO updatePriority(Long id, PriorityUpdateRequestDTO dto);

    List<PriorityResponseDTO> getAllPriorities();

    PriorityResponseDTO getPriorityById(Long id);

    void softDeletePriority(Long id);

    List<PriorityResponseDTO> getAllActivePriorities();

}
