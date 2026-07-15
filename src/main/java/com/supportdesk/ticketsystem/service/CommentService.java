package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.comment.CommentCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.comment.TicketCommentDTO;

import java.util.List;

public interface CommentService {

    TicketCommentDTO addComment(Long ticketId, Long userId, CommentCreateRequestDTO dto);

    List<TicketCommentDTO> getComments(Long ticketId);
}
