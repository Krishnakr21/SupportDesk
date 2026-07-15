package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.response.attachment.TicketAttachmentDTO;
import com.supportdesk.ticketsystem.security.CustomUserDetails;
import com.supportdesk.ticketsystem.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
@Slf4j
public class TicketAttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping
    public ResponseEntity<TicketAttachmentDTO> upload(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        Long userId = currentUser.getUser().getId();
        return ResponseEntity.ok(attachmentService.uploadAttachment(ticketId, userId, file));
    }

    @GetMapping
    public ResponseEntity<List<TicketAttachmentDTO>> getAll(
            @PathVariable Long ticketId
    ) {
        return ResponseEntity.ok(attachmentService.getAttachments(ticketId));
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        attachmentService.deleteAttachment(attachmentId, currentUser.getUser().getId());
        return ResponseEntity.noContent().build();
    }
}
