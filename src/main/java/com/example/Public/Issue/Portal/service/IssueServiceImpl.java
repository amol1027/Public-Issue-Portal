package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.dto.IssueSubmitDTO;
import com.example.Public.Issue.Portal.dto.IssueUpdateDTO;
import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.IssueStatus;
import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.repository.IssueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final EmailService emailService;

    @Autowired
    public IssueServiceImpl(IssueRepository issueRepository, EmailService emailService) {
        this.issueRepository = issueRepository;
        this.emailService = emailService;
    }

    @Override
    public Issue submitIssue(IssueSubmitDTO dto, User submittedBy) {
        Issue issue = new Issue();
        issue.setTitle(dto.getTitle());
        issue.setCategory(dto.getCategory());
        issue.setDescription(dto.getDescription());
        issue.setLocation(dto.getLocation());
        issue.setContactEmail(dto.getContactEmail());
        issue.setSubmittedBy(submittedBy);
        return issueRepository.save(issue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> getAllIssues() {
        return issueRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> getIssuesByUser(User user) {
        return issueRepository.findBySubmittedByOrderByCreatedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Issue> getIssueById(Long id) {
        return issueRepository.findById(id);
    }

    @Override
    public Issue updateIssue(Long id, IssueUpdateDTO dto) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));
        if (dto.getStatus() != null) issue.setStatus(dto.getStatus());
        if (dto.getPriority() != null) issue.setPriority(dto.getPriority());
        if (dto.getAssignedTo() != null) issue.setAssignedTo(dto.getAssignedTo());
        if (dto.getResolutionNote() != null) issue.setResolutionNote(dto.getResolutionNote());
        return issueRepository.save(issue);
    }

    @Override
    public Issue resolveAndNotify(Long id, String resolutionNote) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));
        issue.setStatus(IssueStatus.RESOLVED);
        issue.setResolutionNote(resolutionNote);
        Issue saved = issueRepository.save(issue);

        // Attempt email notification (gracefully skipped if mail not configured)
        String recipientEmail = issue.getContactEmail();
        if (recipientEmail == null && issue.getSubmittedBy() != null) {
            recipientEmail = issue.getSubmittedBy().getEmail();
        }
        if (recipientEmail != null) {
            emailService.sendResolutionNotification(recipientEmail, saved);
        }

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() { return issueRepository.countAll(); }

    @Override
    @Transactional(readOnly = true)
    public long countOpen() { return issueRepository.countByStatus(IssueStatus.OPEN); }

    @Override
    @Transactional(readOnly = true)
    public long countInProgress() { return issueRepository.countByStatus(IssueStatus.IN_PROGRESS); }

    @Override
    @Transactional(readOnly = true)
    public long countResolved() { return issueRepository.countByStatus(IssueStatus.RESOLVED); }
}
