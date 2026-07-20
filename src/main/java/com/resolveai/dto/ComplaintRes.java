package com.resolveai.dto;

import com.resolveai.model.ComplaintCategory;
import com.resolveai.model.ComplaintPriority;
import com.resolveai.model.ComplaintStatus;
import com.resolveai.model.Comment;
import com.resolveai.model.Feedback;

import java.time.Instant;
import java.util.List;

public record ComplaintRes(
    Long id,
    Long userId,
    String userName,
    String title,
    String description,
    ComplaintCategory category,
    ComplaintPriority priority,
    ComplaintStatus status,
    Instant createdAt,
    Instant updatedAt,
    Long assigneeId,
    String assigneeName,
    String resolutionNote,
    String sentimentScore,
    Integer slaHours,
    Boolean isEscalated,
    List<Comment> comments,
    Feedback feedback,
    List<String> aiLogs
) {}
