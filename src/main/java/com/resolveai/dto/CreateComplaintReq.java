package com.resolveai.dto;

import com.resolveai.model.ComplaintCategory;
import com.resolveai.model.ComplaintPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateComplaintReq(
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    String title,

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
    String description,

    @NotNull(message = "Category is required")
    ComplaintCategory category,

    @NotNull(message = "Priority is required")
    ComplaintPriority priority
) {}
