package com.resolveai.controller;

import com.resolveai.dto.*;
import com.resolveai.model.*;
import com.resolveai.service.AgentOrchestrator;
import com.resolveai.service.ComplaintService;
import com.resolveai.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final AgentOrchestrator agentOrchestrator;

    public ComplaintController(ComplaintService complaintService,
                               UserService userService,
                               AgentOrchestrator agentOrchestrator) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.agentOrchestrator = agentOrchestrator;
    }

    private UserSession getAuthSession(String token) {
        return userService.resolveSession(token)
                .orElseThrow(() -> new IllegalArgumentException("Unauthorized. Active session not found."));
    }

    private void verifyAdmin(UserSession session) {
        if (session.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Access Denied: Admin role required for this action.");
        }
    }

    private ComplaintRes mapToResponse(Complaint c) {
        String userName = userService.getUserById(c.getUserId())
                .map(User::getName)
                .orElse("Unknown Submitter");

        String assigneeName = c.getAssigneeId() != null
                ? userService.getUserById(c.getAssigneeId()).map(User::getName).orElse("Unknown Admin")
                : "Unassigned";

        List<Comment> comments = complaintService.getCommentsForComplaint(c.getId());
        Feedback feedback = complaintService.getFeedbackForComplaint(c.getId()).orElse(null);
        List<String> aiLogs = agentOrchestrator.getAuditLogs(c.getId());

        return new ComplaintRes(
                c.getId(),
                c.getUserId(),
                userName,
                c.getTitle(),
                c.getDescription(),
                c.getCategory(),
                c.getPriority(),
                c.getStatus(),
                c.getCreatedAt(),
                c.getUpdatedAt(),
                c.getAssigneeId(),
                assigneeName,
                c.getResolutionNote(),
                c.getSentimentScore(),
                c.getSlaHours(),
                c.getIsEscalated(),
                comments,
                feedback,
                aiLogs
        );
    }

    @PostMapping
    public ResponseEntity<ComplaintRes> create(@RequestHeader("X-Auth") String token,
                                               @Valid @RequestBody CreateComplaintReq req) {
        UserSession session = getAuthSession(token);
        Complaint complaint = complaintService.createComplaint(
                session.getUserId(),
                req.title(),
                req.description(),
                req.category(),
                req.priority()
        );
        return new ResponseEntity<>(mapToResponse(complaint), HttpStatus.CREATED);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ComplaintRes>> getMyComplaints(@RequestHeader("X-Auth") String token) {
        UserSession session = getAuthSession(token);
        List<ComplaintRes> list = complaintService.getMyComplaints(session.getUserId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintRes> getComplaint(@RequestHeader("X-Auth") String token,
                                                     @PathVariable Long id) {
        UserSession session = getAuthSession(token);
        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint ticket not found"));

        // Normal users can only see their own complaints; Admins can see all
        if (session.getRole() != Role.ADMIN && !complaint.getUserId().equals(session.getUserId())) {
            throw new IllegalStateException("Access Denied: You cannot view tickets belonging to other users.");
        }

        return ResponseEntity.ok(mapToResponse(complaint));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> addComment(@RequestHeader("X-Auth") String token,
                                              @PathVariable Long id,
                                              @Valid @RequestBody CommentReq req) {
        UserSession session = getAuthSession(token);
        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint ticket not found"));

        // Check view permissions
        if (session.getRole() != Role.ADMIN && !complaint.getUserId().equals(session.getUserId())) {
            throw new IllegalStateException("Access Denied: You cannot comment on this ticket.");
        }

        Comment comment = complaintService.addComment(
                id,
                session.getUserId(),
                session.getName(),
                session.getRole(),
                req.text()
        );
        return new ResponseEntity<>(comment, HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ComplaintRes> assign(@RequestHeader("X-Auth") String token,
                                               @PathVariable Long id,
                                               @Valid @RequestBody AssignReq req) {
        UserSession session = getAuthSession(token);
        verifyAdmin(session);

        Complaint complaint = complaintService.assignComplaint(id, req.assigneeId());
        return ResponseEntity.ok(mapToResponse(complaint));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ComplaintRes> changeStatus(@RequestHeader("X-Auth") String token,
                                                     @PathVariable Long id,
                                                     @Valid @RequestBody StatusReq req) {
        UserSession session = getAuthSession(token);
        Complaint complaint = complaintService.getComplaintById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint ticket not found"));

        if (session.getRole() == Role.ADMIN) {
            complaint = complaintService.updateStatusByAdmin(id, req.status(), req.resolutionNote());
        } else {
            // User can only transition to CLOSED and only if the ticket is RESOLVED
            if (!complaint.getUserId().equals(session.getUserId())) {
                throw new IllegalStateException("Access Denied: You do not own this ticket.");
            }
            if (req.status() != ComplaintStatus.CLOSED) {
                throw new IllegalArgumentException("Invalid transition: Users can only set tickets to CLOSED.");
            }
            complaint = complaintService.closeComplaintByUser(id, session.getUserId());
        }

        return ResponseEntity.ok(mapToResponse(complaint));
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<Feedback> submitFeedback(@RequestHeader("X-Auth") String token,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody FeedbackReq req) {
        UserSession session = getAuthSession(token);
        Feedback feedback = complaintService.submitFeedback(id, session.getUserId(), req.rating(), req.comments());
        return new ResponseEntity<>(feedback, HttpStatus.CREATED);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ComplaintRes>> search(@RequestHeader("X-Auth") String token,
                                                     @RequestParam(required = false) String status,
                                                     @RequestParam(required = false) String category,
                                                     @RequestParam(required = false) String priority,
                                                     @RequestParam(required = false) String keyword) {
        UserSession session = getAuthSession(token);
        verifyAdmin(session);

        List<ComplaintRes> results = complaintService.searchAndFilter(status, category, priority, keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }
}
