package com.supportdesk.ticketsystem.service;

import com.supportdesk.ticketsystem.dto.request.rating.RatingCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.rating.TicketRatingDTO;

public interface TicketRatingService {

    TicketRatingDTO addRating(Long ticketId, Long customerId, RatingCreateRequestDTO dto);

    TicketRatingDTO getRating(Long ticketId);
}
