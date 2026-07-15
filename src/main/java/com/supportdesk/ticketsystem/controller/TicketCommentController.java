package com.supportdesk.ticketsystem.controller;

import com.supportdesk.ticketsystem.dto.request.comment.CommentCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.comment.TicketCommentDTO;
import com.supportdesk.ticketsystem.security.JwtTokenProvider;
import com.supportdesk.ticketsystem.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
@RequiredArgsConstructor
@Slf4j
public class TicketCommentController {

    private final CommentService commentService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping
    @Operation(summary = "Add a comment to a ticket")
    @ApiResponse(responseCode = "200", description = "Comment added successfully")
    public ResponseEntity<TicketCommentDTO> addComment(
            @PathVariable Long ticketId,
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CommentCreateRequestDTO dto) {

        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        return ResponseEntity.ok(commentService.addComment(ticketId, userId, dto));
    }

    @GetMapping
    @Operation(summary = "Get all comments for a ticket")
    public ResponseEntity<List<TicketCommentDTO>> getComments(@PathVariable Long ticketId) {
        return ResponseEntity.ok(commentService.getComments(ticketId));
    }
}
