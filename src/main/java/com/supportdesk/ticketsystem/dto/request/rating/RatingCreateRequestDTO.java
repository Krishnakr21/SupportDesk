package com.supportdesk.ticketsystem.dto.request.rating;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class RatingCreateRequestDTO {

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    private String feedbackText;
}
