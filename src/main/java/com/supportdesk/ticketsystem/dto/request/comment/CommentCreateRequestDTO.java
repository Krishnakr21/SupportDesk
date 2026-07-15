package com.supportdesk.ticketsystem.dto.request.comment;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class CommentCreateRequestDTO {

    @NotBlank(message = "Comment cannot be empty")
    private String commentText;
}
