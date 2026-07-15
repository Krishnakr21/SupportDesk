package com.supportdesk.ticketsystem.mapper;

import com.supportdesk.ticketsystem.dto.request.rating.RatingCreateRequestDTO;
import com.supportdesk.ticketsystem.dto.response.rating.TicketRatingDTO;
import com.supportdesk.ticketsystem.model.TicketRating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingMapper {

    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    TicketRating toEntity(RatingCreateRequestDTO ratingCreateRequestDTO);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerName", source = "customer.fullName")
    TicketRatingDTO toResponse(TicketRating ticketRating);
}
