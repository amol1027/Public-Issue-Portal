package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.dto.IssueSubmitDTO;
import com.example.Public.Issue.Portal.dto.IssueUpdateDTO;
import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.IssueStatus;
import com.example.Public.Issue.Portal.model.User;

import java.util.List;
import java.util.Optional;

public interface IssueService {
    Issue submitIssue(IssueSubmitDTO dto, User submittedBy);
    List<Issue> getAllIssues();
    List<Issue> getIssuesByUser(User user);
    Optional<Issue> getIssueById(Long id);
    Issue updateIssue(Long id, IssueUpdateDTO dto);
    Issue resolveAndNotify(Long id, String resolutionNote);
    Issue assignToOfficer(Long issueId, Long officerUserId);
    long voteOnIssue(Long issueId, Long voterUserId);
    List<Issue> getAssignedIssues(User officer);
    List<Issue> getIssuesByStatus(IssueStatus status);

    long countAll();
    long countPending();
    long countInProgress();
    long countResolved();
}
