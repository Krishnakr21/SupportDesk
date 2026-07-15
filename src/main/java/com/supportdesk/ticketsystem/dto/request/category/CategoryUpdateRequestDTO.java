package com.supportdesk.ticketsystem.dto.request.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor

public class CategoryUpdateRequestDTO {

    @NotBlank(message = "Category name is required")
    @Size(min = 2, max = 50, message = "category must be 2-50 characters")
    private String name;

    private String description;

    private boolean active;
}
