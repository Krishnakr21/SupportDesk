package com.supportdesk.ticketsystem.service.impl;

import com.supportdesk.ticketsystem.dto.request.rating.RatingCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.rating.TicketRatingDTO;
import com.supportdesk.ticketsystem.exception.custom.BadRequestException;
import com.supportdesk.ticketsystem.exception.custom.ResourceNotFoundException;
import com.supportdesk.ticketsystem.mapper.RatingMapper;
import com.example.ticketsystem.model.*;
import com.supportdesk.ticketsystem.model.Ticket;
import com.supportdesk.ticketsystem.model.TicketRating;
import com.supportdesk.ticketsystem.model.User;
import com.supportdesk.ticketsystem.model.enums.Role;
import com.supportdesk.ticketsystem.model.enums.TicketStatus;
import com.example.ticketsystem.repository.*;
import com.supportdesk.ticketsystem.repository.TicketRatingRepository;
import com.supportdesk.ticketsystem.repository.TicketRepository;
import com.supportdesk.ticketsystem.repository.UserRepository;
import com.supportdesk.ticketsystem.service.TicketRatingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketRatingServiceImpl implements TicketRatingService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketRatingRepository ratingRepository;
    private final RatingMapper ratingMapper;

    @Override
    public TicketRatingDTO addRating(Long ticketId, Long customerId, RatingCreateRequestDTO dto) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new BadRequestException("Only customers can submit ratings.");
        }

        Ticket ticket = ticketRepository.findDetailById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (!ticket.getCustomer().getId().equals(customerId)) {
            throw new BadRequestException("You can rate only your own tickets.");
        }

        if (ticket.getStatus() != TicketStatus.CLOSED) {
            throw new BadRequestException("Rating allowed only when ticket is CLOSED.");
        }

        // Check if rating already exists
        ratingRepository.findByTicketId(ticketId).ifPresent(r -> {
            throw new BadRequestException("Rating already submitted for this ticket.");
        });

        // Convert DTO → Entity
        TicketRating rating = ratingMapper.toEntity(dto);
        rating.setTicket(ticket);
        rating.setCustomer(customer);

        ratingRepository.save(rating);

        log.info("Customer {} submitted rating for ticket {}", customerId, ticketId);

        return ratingMapper.toResponse(rating);
    }

    @Override
    public TicketRatingDTO getRating(Long ticketId) {
        TicketRating rating = ratingRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found"));

        return ratingMapper.toResponse(rating);
    }
}
