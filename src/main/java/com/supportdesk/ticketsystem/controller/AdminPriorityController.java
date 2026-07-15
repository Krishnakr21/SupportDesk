package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.priority.PriorityCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.priority.PriorityUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.priority.PriorityResponseDTO;
import com.supportdesk.ticketsystem.service.PriorityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/priorities")
@RequiredArgsConstructor
@Slf4j
public class AdminPriorityController {

    private final PriorityService priorityService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PriorityResponseDTO> create(@Valid @RequestBody PriorityCreateRequestDTO dto) {
        log.info("Admin API: Creating priority {}", dto.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(priorityService.createPriority(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PriorityResponseDTO> update(@PathVariable Long id,
                                                      @Valid @RequestBody PriorityUpdateRequestDTO dto) {
        log.info("Admin API: Updating priority {}", id);
        return ResponseEntity.ok(priorityService.updatePriority(id, dto));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PriorityResponseDTO>> getAll() {
        return ResponseEntity.ok(priorityService.getAllPriorities());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PriorityResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(priorityService.getPriorityById(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        priorityService.softDeletePriority(id);
        return ResponseEntity.noContent().build();
    }
}
