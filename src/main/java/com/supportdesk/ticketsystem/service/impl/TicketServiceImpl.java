package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.ticket.TicketCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketStatusUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.request.ticket.TicketUpdateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.ticket.TicketDetailDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.TicketMapper;
import com.example.ticketsystem.model.*;
import com.supportdesk.ticketsystem.model.*;
import com.supportdesk.ticketsystem.model.enums.HistoryType;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import com.supportdesk.ticketsystem.model.enums.UserStatus;
import com.example.ticketsystem.repository.*;
import com.supportdesk.ticketsystem.repository.*;
import com.supportdesk.ticketsystem.service.EmailService;
import com.supportdesk.ticketsystem.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PriorityRepository priorityRepository;
    private final TicketMapper ticketMapper;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final EmailService emailService;


    @Override
    @Transactional
    public TicketDetailDTO createTicket(TicketCreateRequestDTO dto, Long userId) {

        log.info("Creating new ticket by user {}", userId);

        // 1. Load customer (creator)
        User customer = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // 2. Load category (must be active & not deleted)
        Category category = categoryRepository.findById(dto.getCategoryId())
                .filter(c -> !c.isDeleted() && c.isActive())
                .orElseThrow(() -> new BadRequestException("Category is inactive or deleted"));

        // 3. Load priority (must be active & not deleted)
        Priority priority = priorityRepository.findById(dto.getPriorityId())
                .filter(p -> !p.isDeleted() && p.isActive())
                .orElseThrow(() -> new BadRequestException("Priority is inactive or deleted"));


        // 4. Convert DTO → Entity
        Ticket ticket = ticketMapper.toEntity(dto);

        // 5. Set additional fields
        ticket.setCustomer(customer);
        ticket.setPriority(priority);
        ticket.setCategory(category);
        ticket.setStatus(TicketStatus.OPEN);

        // SLA deadline
        ticket.setSlaDeadline(LocalDateTime.now().plusHours(priority.getSlaHours()));

        // 6. Save ticket
        ticketRepository.save(ticket);

        // 7. Create history entity
        addHistory(ticket, customer, HistoryType.STATUS_CHANGE, null, "OPEN", "Ticket created");

        log.info("Ticket {} created with OPEN status and history added.", ticket.getId());

        // 10. Return full detail response including history
        Ticket refreshed = ticketRepository.findDetailById(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));


        return ticketMapper.toDetail(refreshed);

    }

    @Override
    @Transactional
    public TicketDetailDTO assignTicket(Long ticketId, Long agentId, Long adminId) {

        // 1. Load ticket
        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (ticket.isDeleted()) {
            throw new BadRequestException("Cannot assign a deleted ticket");
        }

        // 2. Ticket must be OPEN
        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BadRequestException("Only OPEN tickets can be assigned");
        }

        // 3. Load admin user
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only admins can assign tickets");
        }

        // 4. Load agent
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (agent.getRole() != Role.AGENT) {
            throw new BadRequestException("User is not an agent");
        }

        if (agent.getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("Agent is not active");
        }

        // 5. Check if already assigned to same agent
        String oldAgent = ticket.getAgent() == null ? "Unassigned" : ticket.getAgent().getFullName();
        String newAgent = agent.getFullName();

        boolean sameAgent = ticket.getAgent() != null && ticket.getAgent().getId().equals(agentId);

        if (sameAgent) {
            throw new BadRequestException("Ticket is already assigned to this agent");
        }

        // 6. Assign ticket
        ticket.setAgent(agent);
        ticketRepository.save(ticket);

        // 7. Create history
        addHistory(ticket, admin, HistoryType.ASSIGNMENT_CHANGE, oldAgent, newAgent, "Assigned to agent: " + newAgent);

        log.info("Ticket {} assigned from {} → {}", ticketId, oldAgent, newAgent);

        Ticket refreshed = ticketRepository.findDetailById(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        // 📧 EMAIL: Agent assignment
        emailService.sendTicketAssignedEmail(
                agent.getEmail(),
                agent.getFullName(),
                ticket.getId(),
                ticket.getTitle()
        );


        return ticketMapper.toDetail(refreshed);

    }

    @Override
    @Transactional
    public TicketDetailDTO updateStatus(Long ticketId, TicketStatusUpdateRequestDTO dto, Long userId) {

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        TicketStatus oldStatus = ticket.getStatus();
        TicketStatus newStatus = dto.getStatus();

        // -------------------------------
        // SAFETY GUARD 1: Customer can update only their own ticket
        // -------------------------------
        if (actor.getRole() == Role.CUSTOMER) {
            if (!ticket.getCustomer().getId().equals(actor.getId())) {
                throw new BadRequestException("Customers can only update their own tickets.");
            }
        }

        // -------------------------------
        // SAFETY GUARD 2: Agent can update only assigned tickets
        // -------------------------------
        if (actor.getRole() == Role.AGENT) {
            if (ticket.getAgent() == null || !ticket.getAgent().getId().equals(actor.getId())) {
                throw new BadRequestException("Agents can update only tickets assigned to them.");
            }
        }
        // ---------------------------------------------
        // ADMIN REOPEN RULE: CLOSED → OPEN ONLY
        // ---------------------------------------------
        if (actor.getRole() == Role.ADMIN) {
            if (ticket.getStatus() == TicketStatus.CLOSED && newStatus != TicketStatus.OPEN) {
                throw new BadRequestException("Admin can reopen ticket only to OPEN");
            }
        }

        // Validate workflow rules
        validateStatusChangeAccordingToBusinessRules(actor, ticket, newStatus);

        // Apply update
        ticket.setStatus(newStatus);

        // STRICT REOPEN LOGIC
        if (oldStatus == TicketStatus.CLOSED && newStatus == TicketStatus.OPEN) {
            ticket.setAgent(null);
            ticket.setClosedAt(null);
        }

        if (newStatus == TicketStatus.CLOSED)
            ticket.setClosedAt(LocalDateTime.now());

        ticketRepository.save(ticket);

        // Add history
        HistoryType changeType = (oldStatus == TicketStatus.CLOSED && newStatus == TicketStatus.OPEN)
                ? HistoryType.REOPENED
                : HistoryType.STATUS_CHANGE;

        String comment = dto.getComment() != null ? dto.getComment()
                : (oldStatus == TicketStatus.CLOSED && newStatus == TicketStatus.OPEN) ? "Ticket reopened" : "Status updated";

        addHistory(ticket, actor, changeType,
                oldStatus == null ? null : oldStatus.name(),
                newStatus == null ? null : newStatus.name(),
                comment);


        Ticket refreshed = ticketRepository.findDetailById(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

// 📧 EMAIL NOTIFICATIONS (send only on real status change)
        if (oldStatus != newStatus && newStatus == TicketStatus.RESOLVED) {
            emailService.sendTicketResolvedEmail(
                    ticket.getCustomer().getEmail(),
                    ticket.getCustomer().getFullName(),
                    ticket.getId(),
                    ticket.getTitle()
            );
        }

        if (oldStatus != newStatus && newStatus == TicketStatus.CLOSED) {
            emailService.sendTicketClosedEmail(
                    ticket.getCustomer().getEmail(),
                    ticket.getCustomer().getFullName(),
                    ticket.getId(),
                    ticket.getTitle()
            );
        }

        if (oldStatus == TicketStatus.CLOSED && newStatus == TicketStatus.OPEN) {
            emailService.sendTicketReopenedEmail(
                    ticket.getCustomer().getEmail(),
                    ticket.getCustomer().getFullName(),
                    ticket.getId(),
                    ticket.getTitle()
            );
        }

        return ticketMapper.toDetail(refreshed);
    }

    private void validateStatusChangeAccordingToBusinessRules(User actor, Ticket ticket, TicketStatus newStatus) {

        TicketStatus current = ticket.getStatus();

        switch (actor.getRole()) {

            case CUSTOMER:
                // Customer can only CLOSE → when RESOLVED
                if (newStatus != TicketStatus.CLOSED)
                    throw new BadRequestException("Customers can only close a resolved ticket.");

                if (current != TicketStatus.RESOLVED)
                    throw new BadRequestException("Customer can close ticket only after it is resolved.");
                break;

            case AGENT:
                // Allowed agent transitions:
                // OPEN → IN_PROGRESS
                if (current == TicketStatus.OPEN && newStatus == TicketStatus.IN_PROGRESS)
                    return;

                // IN_PROGRESS → RESOLVED
                if (current == TicketStatus.IN_PROGRESS && newStatus == TicketStatus.RESOLVED)
                    return;

                // RESOLVED → CLOSED
                if (current == TicketStatus.RESOLVED && newStatus == TicketStatus.CLOSED)
                    return;

                throw new BadRequestException("Invalid status transition for Agent.");

            case ADMIN:
                // Allow admin to reopen CLOSED → OPEN
                if (current == TicketStatus.CLOSED && newStatus == TicketStatus.OPEN) {
                    return;
                }

                // Admin should NOT directly move OPEN → IN_PROGRESS (that is AGENT responsibility)
                // Admin should NOT directly RESOLVE or CLOSE a ticket
                if (newStatus == TicketStatus.IN_PROGRESS ||
                        newStatus == TicketStatus.RESOLVED ||
                        newStatus == TicketStatus.CLOSED) {
                    throw new BadRequestException("Admin cannot directly change status to " + newStatus);
                }

                return; // allow other transitions if needed


            default:
                throw new BadRequestException("Unauthorized role.");
        }
    }

    /**
     * Recalculate SLA when priority changes.
     * If oldPriority is null or id differs, reset SLA to now + newPriority.slaHours.
     */
    private void updateSlaDeadlineIfPriorityChanged(Ticket ticket, Priority newPriority, Priority oldPriority) {
        if (newPriority == null) return;

        if (oldPriority != null && oldPriority.getId() != null && oldPriority.getId().equals(newPriority.getId())) {
            // same priority -> no change
            return;
        }

        // Recalculate SLA
        ticket.setSlaDeadline(LocalDateTime.now().plusHours(newPriority.getSlaHours()));
    }


    /**
     * Helper to create and persist ticket history consistently.
     * Returns the saved TicketHistory if caller needs it.
     */
    private TicketHistory addHistory(
            Ticket ticket,
            User actor,
            HistoryType type,
            String oldValue,
            String newValue,
            String comment
    ) {
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setPerformedBy(actor);
        history.setChangeType(type);
        history.setOldValue(oldValue);
        history.setNewValue(newValue);
        history.setComment(comment);

        ticketHistoryRepository.save(history);
        ticket.getHistory().add(history);

        return history;
    }

    @Override
    @Transactional
    public TicketDetailDTO updateTicket(Long ticketId, TicketUpdateRequestDTO dto, Long userId) {

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (ticket.isDeleted()) {
            throw new BadRequestException("Cannot update a deleted ticket");
        }

        TicketStatus status = ticket.getStatus();

        // =============================
        // BEFORE updating, capture OLD VALUES
        // =============================
        String oldTitle = ticket.getTitle();
        String oldDescription = ticket.getDescription();
        String oldPriority = ticket.getPriority() != null ? ticket.getPriority().getName() : "N/A";
        String oldCategory = ticket.getCategory() != null ? ticket.getCategory().getName() : "N/A";


        // ===================================
        // ROLE-BASED UPDATE RULES
        // ===================================
        if (actor.getRole() == Role.CUSTOMER) {

            if (!ticket.getCustomer().getId().equals(actor.getId())) {
                throw new BadRequestException("Customer can edit only their own ticket.");
            }

            if (status != TicketStatus.OPEN) {
                throw new BadRequestException("Customer can edit ticket only when status is OPEN.");
            }

            ticket.setTitle(dto.getTitle());
            ticket.setDescription(dto.getDescription());

            Priority priority = priorityRepository.findById(dto.getPriorityId())
                    .orElseThrow(() -> new BadRequestException("Invalid priority ID"));

            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new BadRequestException("Invalid category ID"));

            Priority oldPriorityObj = ticket.getPriority();

            ticket.setPriority(priority);
            ticket.setCategory(category);

            // central SLA recalculation
            updateSlaDeadlineIfPriorityChanged(ticket, priority, oldPriorityObj);


        }

        if (actor.getRole() == Role.AGENT) {
            if (ticket.getAgent() == null || !ticket.getAgent().getId().equals(actor.getId())) {
                throw new BadRequestException("Agents can edit only their assigned tickets.");
            }
            ticket.setDescription(dto.getDescription());
        }

        if (actor.getRole() == Role.ADMIN) {

            ticket.setTitle(dto.getTitle());
            ticket.setDescription(dto.getDescription());

            Priority priority = priorityRepository.findById(dto.getPriorityId())
                    .orElseThrow(() -> new BadRequestException("Invalid priority ID"));

            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new BadRequestException("Invalid category ID"));

            Priority oldPriorityObj = ticket.getPriority();

            ticket.setPriority(priority);
            ticket.setCategory(category);

            // central SLA recalculation
            updateSlaDeadlineIfPriorityChanged(ticket, priority, oldPriorityObj);
        }


        // ===================================
        // ATTACHMENT ADD / REMOVE
        // ===================================

        // REMOVE attachments
        if (dto.getRemoveAttachmentIds() != null) {
            dto.getRemoveAttachmentIds().forEach(id -> {
                ticket.getAttachments().removeIf(att -> att.getId().equals(id));

                // Add history for removal
                addHistory(ticket, actor, HistoryType.TICKET_EDITED, "Attachment", "Removed", "Attachment removed: ID = " + id);

            });
        }

        // ADD new attachments
        if (dto.getNewAttachments() != null) {
            for (MultipartFile file : dto.getNewAttachments()) {
                TicketAttachment attachment = new TicketAttachment();
                attachment.setFileName(file.getOriginalFilename());
                attachment.setTicket(ticket);
                ticket.getAttachments().add(attachment);

                // Add history for new attachment
                addHistory(ticket, actor, HistoryType.TICKET_EDITED, null, "Attachment added: " + file.getOriginalFilename(), "Attachment added");

            }
        }

        ticketRepository.save(ticket);

        // ===================================
        // MAIN FIELD UPDATE HISTORY ENTRY
        // ===================================

        String oldData = "title=" + oldTitle +
                ", desc=" + oldDescription +
                ", priority=" + oldPriority +
                ", category=" + oldCategory;

        String newData = "title=" + ticket.getTitle() +
                ", desc=" + ticket.getDescription() +
                ", priority=" + (ticket.getPriority() != null ? ticket.getPriority().getName() : "N/A") +
                ", category=" + (ticket.getCategory() != null ? ticket.getCategory().getName() : "N/A");


        addHistory(ticket, actor, HistoryType.TICKET_EDITED, oldData, newData, "Ticket updated");


        Ticket refreshed = ticketRepository.findDetailById(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        return ticketMapper.toDetail(refreshed);
    }


    @Override
    @Transactional
    public TicketDetailDTO updateAgentDescription(Long ticketId, String description, Long userId) {

        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        // VALIDATE ROLE
        if (actor.getRole() != Role.AGENT) {
            throw new BadRequestException("Only agents can update ticket description.");
        }

        // Ensure ticket is assigned to this agent
        if (ticket.getAgent() == null || !ticket.getAgent().getId().equals(actor.getId())) {
            throw new BadRequestException("Agents can update only their assigned tickets.");
        }
        String oldDescription = ticket.getDescription();

        // Update only description
        ticket.setDescription(description);
        ticketRepository.save(ticket);

        // Add history

        addHistory(ticket, actor, HistoryType.TICKET_EDITED, oldDescription, description, "Agent updated ticket description");

        Ticket refreshed = ticketRepository.findDetailById(ticket.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        return ticketMapper.toDetail(refreshed);


    }

    @Override
    @Transactional(readOnly = true)
    public TicketDetailDTO getTicketDetail(Long ticketId, Long userId) {

        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        switch (user.getRole()) {

            case ADMIN:
                // Admin can view any ticket
                break;

            case AGENT:
                boolean isAssignedAgent =
                        ticket.getAgent() != null &&
                                ticket.getAgent().getId().equals(userId);

                boolean isCreator =
                        ticket.getCustomer() != null &&
                                ticket.getCustomer().getId().equals(userId);

                if (!isAssignedAgent && !isCreator) {
                    throw new BadRequestException("Access denied");
                }
                break;

            case CUSTOMER:
                if (ticket.getCustomer() == null ||
                        !ticket.getCustomer().getId().equals(userId)) {
                    throw new BadRequestException("Access denied");
                }
                break;

            default:
                throw new BadRequestException("Invalid role");
        }

        return ticketMapper.toDetail(ticket);
    }
    @Override
    @Transactional
    public TicketDetailDTO cloneTicket(Long ticketId, Long adminId) {

        // 1️⃣ Load original ticket
        Ticket original = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (original.isDeleted()) {
            throw new BadRequestException("Cannot clone a deleted ticket");
        }

        // 2️⃣ Load admin
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only admin can clone tickets");
        }

        // 3️⃣ Create cloned ticket (IMPORTANT PART)
        Ticket clone = new Ticket();
        clone.setTitle(original.getTitle());
        clone.setDescription(original.getDescription());
        clone.setPriority(original.getPriority());
        clone.setCategory(original.getCategory());
        clone.setCustomer(original.getCustomer());

        // Reset workflow fields
        clone.setStatus(TicketStatus.OPEN);
        clone.setAgent(null);
        clone.setClosedAt(null);
        clone.setDeleted(false);

        // Recalculate SLA (industry rule)
        clone.setSlaDeadline(
                LocalDateTime.now().plusHours(
                        original.getPriority().getSlaHours()
                )
        );

        // 4️⃣ Save cloned ticket
        ticketRepository.save(clone);

        // 5️⃣ Add history entry (AUDITABLE)
        addHistory(
                clone,
                admin,
                HistoryType.CLONED_FROM_TICKET,
                "Original Ticket ID: " + original.getId(),
                "New Ticket ID: " + clone.getId(),
                "Ticket cloned by admin"
        );

        // 6️⃣ Reload full detail
        Ticket refreshed = ticketRepository.findDetailById(clone.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cloned ticket not found"));

        return ticketMapper.toDetail(refreshed);
    }


}