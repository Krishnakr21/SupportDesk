package com.supportdesk.ticketsystem.dto.request.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@NoArgsConstructor

public class TicketUpdateRequestDTO {

    @NotBlank(message = "Title cannot be empty")
    private String title;

    @NotBlank(message = "Description cannot be empty")
    private String description;

    @NotNull(message = "Priority ID is required")
    private Long priorityId;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    private List<MultipartFile> newAttachments;
    private List<Long> removeAttachmentIds;
}
