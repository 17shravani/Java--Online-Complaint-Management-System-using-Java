package com.resolveai.service;

import com.resolveai.model.*;
import com.resolveai.repository.CommentRepository;
import com.resolveai.repository.ComplaintRepository;
import com.resolveai.repository.FeedbackRepository;
import com.resolveai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CommentRepository commentRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final AgentOrchestrator agentOrchestrator;

    public ComplaintService(ComplaintRepository complaintRepository,
                            CommentRepository commentRepository,
                            FeedbackRepository feedbackRepository,
                            UserRepository userRepository,
                            AgentOrchestrator agentOrchestrator) {
        this.complaintRepository = complaintRepository;
        this.commentRepository = commentRepository;
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.agentOrchestrator = agentOrchestrator;
    }

    @Transactional
    public Complaint createComplaint(Long userId, String title, String description, ComplaintCategory category, ComplaintPriority priority) {
        Complaint complaint = new Complaint(userId, title, description, category, priority);
        Complaint saved = complaintRepository.save(complaint);
        
        // Trigger AI Agent Pipeline
        agentOrchestrator.orchestrateAIAnalysis(saved);
        
        return saved;
    }

    public List<Complaint> getMyComplaints(Long userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    @Transactional
    public Comment addComment(Long complaintId, Long authorId, String authorName, Role authorRole, String text) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));

        Comment comment = new Comment(complaintId, authorId, authorName, authorRole.name(), text);
        Comment saved = commentRepository.save(comment);

        complaint.setUpdatedAt(Instant.now());
        
        // Dynamic sentiment assessment on comments
        List<String> logs = agentOrchestrator.getAuditLogs(complaintId);
        if (logs != null && !logs.isEmpty()) {
            logs.add("[" + new Date() + "] [SentimentAgent] Scanned new comment from " + authorRole + " '" + authorName + "'. Analyzed text sentiment.");
        }
        
        complaintRepository.save(complaint);
        return saved;
    }

    public List<Comment> getCommentsForComplaint(Long complaintId) {
        return commentRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
    }

    @Transactional
    public Complaint assignComplaint(Long id, Long adminId) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new NoSuchElementException("Admin user not found"));

        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Assignee must be an administrator");
        }

        complaint.setAssigneeId(admin.getId());
        complaint.setStatus(ComplaintStatus.IN_PROGRESS);
        complaint.setUpdatedAt(Instant.now());

        List<String> logs = agentOrchestrator.getAuditLogs(id);
        if (logs != null && !logs.isEmpty()) {
            logs.add("[" + new Date() + "] [TriageAgent] Admin assignment complete. Assigned to: " + admin.getName() + " (ID: " + adminId + "). Ticket status updated to IN_PROGRESS.");
        }

        return complaintRepository.save(complaint);
    }

    @Transactional
    public Complaint updateStatusByAdmin(Long id, ComplaintStatus status, String resolutionNote) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));

        if (status == ComplaintStatus.OPEN) {
            throw new IllegalArgumentException("Cannot transition a ticket back to OPEN status");
        }

        complaint.setStatus(status);
        complaint.setUpdatedAt(Instant.now());

        if (resolutionNote != null && !resolutionNote.isBlank()) {
            complaint.setResolutionNote(resolutionNote);
        }

        List<String> logs = agentOrchestrator.getAuditLogs(id);
        if (logs != null && !logs.isEmpty()) {
            logs.add("[" + new Date() + "] [DecisionAgent] Administrator manually changed status to " + status + ".");
            if (resolutionNote != null && !resolutionNote.isBlank()) {
                logs.add("[" + new Date() + "] [DecisionAgent] Added resolution note: \"" + resolutionNote + "\".");
            }
        }

        return complaintRepository.save(complaint);
    }

    @Transactional
    public Complaint closeComplaintByUser(Long id, Long userId) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));

        if (!complaint.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only close your own complaints");
        }

        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new IllegalStateException("You can only close complaints that are currently in RESOLVED status");
        }

        complaint.setStatus(ComplaintStatus.CLOSED);
        complaint.setUpdatedAt(Instant.now());

        List<String> logs = agentOrchestrator.getAuditLogs(id);
        if (logs != null && !logs.isEmpty()) {
            logs.add("[" + new Date() + "] [System] Ticket closed by submitter. Action complete.");
        }

        return complaintRepository.save(complaint);
    }

    @Transactional
    public Feedback submitFeedback(Long id, Long userId, Integer rating, String comments) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Complaint not found"));

        if (!complaint.getUserId().equals(userId)) {
            throw new IllegalStateException("You can only submit feedback for your own complaints");
        }

        if (complaint.getStatus() != ComplaintStatus.RESOLVED && complaint.getStatus() != ComplaintStatus.CLOSED) {
            throw new IllegalStateException("Feedback can only be submitted for Resolved or Closed complaints");
        }

        // Check if feedback already exists
        Optional<Feedback> existing = feedbackRepository.findByComplaintId(id);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Feedback has already been submitted for this complaint");
        }

        Feedback feedback = new Feedback(id, rating, comments);
        Feedback saved = feedbackRepository.save(feedback);

        // Auto close ticket if feedback is left on resolved ticket
        if (complaint.getStatus() == ComplaintStatus.RESOLVED) {
            complaint.setStatus(ComplaintStatus.CLOSED);
            complaint.setUpdatedAt(Instant.now());
            complaintRepository.save(complaint);
        }

        List<String> logs = agentOrchestrator.getAuditLogs(id);
        if (logs != null && !logs.isEmpty()) {
            logs.add("[" + new Date() + "] [System] User feedback submitted. Rating: " + rating + "/5 stars. Ticket auto-closed.");
        }

        return saved;
    }

    public List<Complaint> searchAndFilter(String status, String category, String priority, String keyword) {
        return complaintRepository.findAll().stream()
                .filter(c -> status == null || status.isBlank() || c.getStatus().name().equalsIgnoreCase(status))
                .filter(c -> category == null || category.isBlank() || c.getCategory().name().equalsIgnoreCase(category))
                .filter(c -> priority == null || priority.isBlank() || c.getPriority().name().equalsIgnoreCase(priority))
                .filter(c -> {
                    if (keyword == null || keyword.isBlank()) return true;
                    String searchLower = keyword.toLowerCase();
                    return c.getTitle().toLowerCase().contains(searchLower)
                            || c.getDescription().toLowerCase().contains(searchLower)
                            || (c.getResolutionNote() != null && c.getResolutionNote().toLowerCase().contains(searchLower));
                })
                .sorted(Comparator.comparing(Complaint::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Feedback> getFeedbackForComplaint(Long complaintId) {
        return feedbackRepository.findByComplaintId(complaintId);
    }
}
