package com.resolveai.dto;

import com.resolveai.model.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public record StatusReq(
    @NotNull(message = "Status is required")
    ComplaintStatus status,
    
    String resolutionNote
) {}
