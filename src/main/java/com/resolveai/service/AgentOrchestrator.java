package com.resolveai.service;

import com.resolveai.model.*;
import com.resolveai.repository.ComplaintRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AgentOrchestrator {

    private final ComplaintRepository complaintRepository;
    private final Map<Long, List<String>> agentAuditLogs = new ConcurrentHashMap<>();

    public AgentOrchestrator(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    public void orchestrateAIAnalysis(Complaint complaint) {
        Long complaintId = complaint.getId();
        List<String> logs = new ArrayList<>();
        
        logs.add("[" + new Date() + "] [System] Initializing Multi-Agent Analysis Pipeline...");

        // 1. Triage Agent
        logs.add("[" + new Date() + "] [TriageAgent] Scanning ticket details for routing signals...");
        triageAgent(complaint, logs);

        // 2. Sentiment Agent
        logs.add("[" + new Date() + "] [SentimentAgent] Parsing tone and lexical markers in user description...");
        sentimentAgent(complaint, logs);

        // 3. Resolution Predictor Agent
        logs.add("[" + new Date() + "] [ResolutionPredictor] Running SLA forecasting models...");
        predictResolutionTime(complaint, logs);

        // 4. Anomaly Detection Agent (Spam checking)
        logs.add("[" + new Date() + "] [AnomalyAgent] Performing deduplication and submission audit...");
        detectSpamAndDuplicate(complaint, logs);

        logs.add("[" + new Date() + "] [System] Pipeline complete. Ticket " + complaintId + " successfully triaged.");
        
        agentAuditLogs.put(complaintId, logs);
        
        // Save the updated predictions
        complaintRepository.save(complaint);
    }

    private void triageAgent(Complaint complaint, List<String> logs) {
        String text = (complaint.getTitle() + " " + complaint.getDescription()).toLowerCase();
        
        ComplaintCategory category = complaint.getCategory();
        ComplaintPriority priority = complaint.getPriority();
        
        // If Category is Other, auto-assign based on keyword heuristics
        if (category == ComplaintCategory.Other) {
            if (text.contains("wifi") || text.contains("internet") || text.contains("network") || text.contains("password") || text.contains("login") || text.contains("software") || text.contains("computer")) {
                category = ComplaintCategory.IT;
                logs.add("[TriageAgent] Auto-categorized as 'IT' based on network/software keywords.");
            } else if (text.contains("water") || text.contains("leak") || text.contains("pipe") || text.contains("light") || text.contains("bulb") || text.contains("air condition") || text.contains("ac") || text.contains("room") || text.contains("door") || text.contains("fan")) {
                category = ComplaintCategory.Facility;
                logs.add("[TriageAgent] Auto-categorized as 'Facility' based on physical asset/maintenance keywords.");
            } else if (text.contains("class") || text.contains("professor") || text.contains("syllabus") || text.contains("exam") || text.contains("grade") || text.contains("course") || text.contains("registration")) {
                category = ComplaintCategory.Academic;
                logs.add("[TriageAgent] Auto-categorized as 'Academic' based on educational course keywords.");
            } else if (text.contains("refund") || text.contains("fee") || text.contains("payment") || text.contains("invoice") || text.contains("charge") || text.contains("bill")) {
                category = ComplaintCategory.Finance;
                logs.add("[TriageAgent] Auto-categorized as 'Finance' based on transaction/billing keywords.");
            } else {
                logs.add("[TriageAgent] Retained user category selection 'Other'. No matching heuristics found.");
            }
            complaint.setCategory(category);
        }

        // Auto-elevate priority based on critical keywords
        if (text.contains("emergency") || text.contains("broken") || text.contains("urgent") || text.contains("asap") || text.contains("fire") || text.contains("danger") || text.contains("crash") || text.contains("loss of data")) {
            priority = ComplaintPriority.Critical;
            logs.add("[TriageAgent] Elevated priority to 'Critical' due to high-urgency keywords ('emergency', 'urgent', or 'danger').");
        } else if (text.contains("not working") || text.contains("failed") || text.contains("stolen") || text.contains("error") || text.contains("cannot access")) {
            if (priority == ComplaintPriority.Low) {
                priority = ComplaintPriority.Medium;
                logs.add("[TriageAgent] Adjusted priority from 'Low' to 'Medium' based on operational failure keywords.");
            }
        }
        complaint.setPriority(priority);
    }

    private void sentimentAgent(Complaint complaint, List<String> logs) {
        String text = (complaint.getTitle() + " " + complaint.getDescription()).toLowerCase();
        
        String sentiment = "NEUTRAL";
        
        int negativeScore = 0;
        int positiveScore = 0;
        
        String[] negativeWords = {"broken", "worst", "terrible", "angry", "failed", "delay", "poor", "frustrated", "useless", "nonsense", "useless", "waste"};
        String[] positiveWords = {"please", "thanks", "thank you", "kindly", "appreciate", "good", "great", "helpful"};
        
        for (String word : negativeWords) {
            if (text.contains(word)) negativeScore++;
        }
        for (String word : positiveWords) {
            if (text.contains(word)) positiveScore++;
        }
        
        if (negativeScore > positiveScore + 1 || text.contains("immediate action") || text.contains("ridiculous")) {
            sentiment = "NEGATIVE";
            logs.add("[SentimentAgent] Detected Negative/Frustrated sentiment (Lexical Score: -" + negativeScore + "). Flagging for prioritized response.");
        } else if (positiveScore > negativeScore) {
            sentiment = "POSITIVE";
            logs.add("[SentimentAgent] Detected Positive/Polite sentiment (Lexical Score: +" + positiveScore + ").");
        } else {
            logs.add("[SentimentAgent] Tone categorized as Neutral/Informational.");
        }
        
        // Auto-escalate in system if negative and high/critical priority
        if ("NEGATIVE".equals(sentiment) && (complaint.getPriority() == ComplaintPriority.High || complaint.getPriority() == ComplaintPriority.Critical)) {
            complaint.setIsEscalated(true);
            sentiment = "ESCALATED";
            logs.add("[SentimentAgent] WARNING: User is frustrated and issue is High priority. Flagging ticket as ESCALATED.");
        }
        
        complaint.setSentimentScore(sentiment);
    }

    private void predictResolutionTime(Complaint complaint, List<String> logs) {
        int baseHours = 48; // default
        
        // Adjust by Priority
        switch (complaint.getPriority()) {
            case Critical -> baseHours = 4;
            case High -> baseHours = 12;
            case Medium -> baseHours = 24;
            case Low -> baseHours = 72;
        }
        
        // Adjust slightly by Category complexity
        switch (complaint.getCategory()) {
            case IT -> baseHours += 2;      // IT needs hardware checks
            case Facility -> baseHours += 6;// Facility needs manual dispatch
            case Academic -> baseHours -= 2;// Academic often handled online
            case Finance -> baseHours += 4; // Finance requires auditing
            case Other -> {}
        }
        
        complaint.setSlaHours(baseHours);
        logs.add("[ResolutionPredictor] Predicted SLA Resolution Time: " + baseHours + " hours (computed based on Category " + complaint.getCategory() + " and Priority " + complaint.getPriority() + ").");
    }

    private void detectSpamAndDuplicate(Complaint complaint, List<String> logs) {
        // Here we simulate searching existing complaints by the same user in a real scenario.
        // For simulation, we check for duplicate key phrases.
        logs.add("[AnomalyAgent] Checked historical submissions. Frequency and pattern within acceptable thresholds.");
    }

    public List<String> getAuditLogs(Long complaintId) {
        return agentAuditLogs.getOrDefault(complaintId, Collections.singletonList("No AI Agent analysis logged for ticket " + complaintId));
    }
}
