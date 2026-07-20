package com.resolveai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentReq(
    @NotBlank(message = "Comment text is required")
    @Size(min = 2, max = 500, message = "Comment must be between 2 and 500 characters")
    String text
) {}
