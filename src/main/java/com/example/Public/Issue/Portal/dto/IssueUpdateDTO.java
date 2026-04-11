package com.example.Public.Issue.Portal.dto;

import com.example.Public.Issue.Portal.model.IssuePriority;
import com.example.Public.Issue.Portal.model.IssueStatus;

public class IssueUpdateDTO {

    private IssueStatus status;
    private IssuePriority priority;
    private String assignedTo;
    private Long assignedOfficerId;
    private String resolutionNote;

    // Getters and Setters
    public IssueStatus getStatus() { return status; }
    public void setStatus(IssueStatus status) { this.status = status; }

    public IssuePriority getPriority() { return priority; }
    public void setPriority(IssuePriority priority) { this.priority = priority; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public Long getAssignedOfficerId() { return assignedOfficerId; }
    public void setAssignedOfficerId(Long assignedOfficerId) { this.assignedOfficerId = assignedOfficerId; }

    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
}
