package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;
import com.supportdesk.ticketsystem.service.PriorityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/priorities")
@RequiredArgsConstructor
public class PriorityController {

    private final PriorityService priorityService;

    @GetMapping
    public List<PriorityResponseDTO> getActivePriorities() {
        return priorityService.getAllActivePriorities();
    }
}

