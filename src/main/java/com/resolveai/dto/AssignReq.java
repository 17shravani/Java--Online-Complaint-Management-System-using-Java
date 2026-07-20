package com.resolveai.dto;

import jakarta.validation.constraints.NotNull;

public record AssignReq(
    @NotNull(message = "Assignee ID is required")
    Long assigneeId
) {}
