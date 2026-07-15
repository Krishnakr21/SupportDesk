package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.response.attachment.TicketAttachmentDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.AttachmentMapper;
import com.example.ticketsystem.model.*;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.model.TicketAttachment;
import com.supportdesk.ticketsystem.model.TicketHistory;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.HistoryType;
import com.example.ticketsystem.repository.*;
import com.supportdesk.ticketsystem.repository.TicketAttachmentRepository;
import com.supportdesk.ticketsystem.repository.TicketHistoryRepository;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.service.AttachmentService;
import com.supportdesk.ticketsystem.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class AttachmentServiceImpl implements AttachmentService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final TicketHistoryRepository historyRepository;
    private final AttachmentMapper attachmentMapper;
    private final FileStorageUtil storageUtil;

    @Override
    public TicketAttachmentDTO uploadAttachment(Long ticketId, Long userId, MultipartFile file) {

        // -------------------------
        // Validate Ticket & User
        // -------------------------
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateUserPermission(ticket, actor);

        // -------------------------
        // Validate File
        // -------------------------
        validateFile(file);

        // -------------------------
        // Store file locally
        // -------------------------
        String fileUrl = storageUtil.saveFile(ticketId, file);

        TicketAttachment attachment = new TicketAttachment();
        attachment.setTicket(ticket);
        attachment.setUploadedBy(actor);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileUrl(fileUrl);
        attachment.setFileType(file.getContentType());
        attachment.setFileSize(file.getSize());

        attachmentRepository.save(attachment);

        // --------------------------
        // Add history entry
        // --------------------------
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setPerformedBy(actor);
        history.setChangeType(HistoryType.TICKET_EDITED);
        history.setComment("Attachment added: " + file.getOriginalFilename());
        historyRepository.save(history);

        return attachmentMapper.toResponse(attachment);
    }


    @Override
    public void deleteAttachment(Long attachmentId, Long userId) {

        TicketAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = attachment.getTicket();
        validateUserPermission(ticket, actor);

        storageUtil.deleteFile(attachment.getFileUrl());
        attachmentRepository.delete(attachment);

        // Log history
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setPerformedBy(actor);
        history.setChangeType(HistoryType.TICKET_EDITED);
        history.setComment("Attachment removed: " + attachment.getFileName());
        historyRepository.save(history);

        log.info("Attachment {} removed by {}", attachmentId, userId);
    }

    @Override
    public List<TicketAttachmentDTO> getAttachments(Long ticketId) {
        return attachmentRepository.findByTicketId(ticketId)
                .stream().map(attachmentMapper::toResponse)
                .toList();
    }


    private void validateUserPermission(Ticket ticket, User user) {
        switch (user.getRole()) {
            case CUSTOMER -> {
                if (!ticket.getCustomer().getId().equals(user.getId()))
                    throw new BadRequestException("Customers can upload only to their own tickets");
            }
            case AGENT -> {
                if (ticket.getAgent() == null ||
                        !ticket.getAgent().getId().equals(user.getId()))
                    throw new BadRequestException("Agents can upload only to assigned tickets");
            }
            case ADMIN -> {
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new BadRequestException("File is empty");

        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize)
            throw new BadRequestException("File exceeds 10MB limit");

        String type = file.getContentType();

        if (!(
                type.equals("image/jpeg") ||
                        type.equals("image/png") ||
                        type.equals("application/pdf") ||
                        type.equals("application/zip") ||
                        type.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        )) {
            throw new BadRequestException("Unsupported file type");
        }
    }
}
