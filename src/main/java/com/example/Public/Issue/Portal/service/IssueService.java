package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.dto.IssueSubmitDTO;
import com.example.Public.Issue.Portal.dto.IssueUpdateDTO;
import com.example.Public.Issue.Portal.model.Issue;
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

    long countAll();
    long countOpen();
    long countInProgress();
    long countResolved();
}
