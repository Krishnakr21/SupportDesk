package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.comment.CommentCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.comment.TicketCommentDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.CommentMapper;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.model.TicketComment;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.repository.TicketCommentRepository;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CommentServiceImpl implements CommentService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketCommentRepository commentRepository;
    private final CommentMapper commentMapper;

    @Override
    public TicketCommentDTO addComment(Long ticketId, Long userId, CommentCreateRequestDTO dto) {

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        // =============================
        // ROLE PERMISSION RULES
        // =============================

        if (actor.getRole() == Role.CUSTOMER) {
            if (!ticket.getCustomer().getId().equals(actor.getId())) {
                throw new BadRequestException("Customers can comment only on their own ticket.");
            }
        }

        if (actor.getRole() == Role.AGENT) {
            if (ticket.getAgent() == null || !ticket.getAgent().getId().equals(actor.getId())) {
                throw new BadRequestException("Agents can comment only on assigned tickets.");
            }
        }

        // Admin → Allowed on all tickets

        // =============================
        // CREATE COMMENT
        // =============================
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setCommentedBy(actor);
        comment.setCommentText(dto.getCommentText());

        commentRepository.save(comment);

        log.info("User {} added comment on ticket {}", userId, ticketId);

        return commentMapper.toResponse(comment);
    }

    @Override
    public List<TicketCommentDTO> getComments(Long ticketId) {

        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(commentMapper::toResponse)
                .toList();
    }
}
