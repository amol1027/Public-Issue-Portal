package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.dto.IssueSubmitDTO;
import com.example.Public.Issue.Portal.dto.IssueUpdateDTO;
import com.example.Public.Issue.Portal.model.ComplaintCategory;
import com.example.Public.Issue.Portal.model.ComplaintUpdate;
import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.IssueStatus;
import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.model.Vote;
import com.example.Public.Issue.Portal.repository.ComplaintCategoryRepository;
import com.example.Public.Issue.Portal.repository.ComplaintUpdateRepository;
import com.example.Public.Issue.Portal.repository.IssueRepository;
import com.example.Public.Issue.Portal.repository.UserRepository;
import com.example.Public.Issue.Portal.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final VoteRepository voteRepository;
    private final ComplaintCategoryRepository complaintCategoryRepository;
    private final ComplaintUpdateRepository complaintUpdateRepository;
    private final EmailService emailService;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    @Autowired
    public IssueServiceImpl(IssueRepository issueRepository,
                            UserRepository userRepository,
                            VoteRepository voteRepository,
                            ComplaintCategoryRepository complaintCategoryRepository,
                            ComplaintUpdateRepository complaintUpdateRepository,
                            EmailService emailService,
                            FileStorageService fileStorageService,
                            NotificationService notificationService) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.voteRepository = voteRepository;
        this.complaintCategoryRepository = complaintCategoryRepository;
        this.complaintUpdateRepository = complaintUpdateRepository;
        this.emailService = emailService;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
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
        if (dto.getCategoryId() != null) {
            ComplaintCategory category = complaintCategoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));
            issue.setCategoryRef(category);
            issue.setCategory(category.getName());
        }
        issue.setImagePath(fileStorageService.storeComplaintImage(dto.getImage()));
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
        IssueStatus previousStatus = issue.getStatus();
        if (dto.getStatus() != null) issue.setStatus(dto.getStatus());
        if (dto.getPriority() != null) issue.setPriority(dto.getPriority());
        if (dto.getAssignedTo() != null) issue.setAssignedTo(dto.getAssignedTo());
        if (dto.getAssignedOfficerId() != null) {
            User officer = userRepository.findById(dto.getAssignedOfficerId())
                    .orElseThrow(() -> new RuntimeException("Officer not found: " + dto.getAssignedOfficerId()));
            issue.setAssignedOfficer(officer);
            issue.setAssignedTo(officer.getFullName());
        }
        if (dto.getResolutionNote() != null) issue.setResolutionNote(dto.getResolutionNote());
        Issue saved = issueRepository.save(issue);

        if (dto.getStatus() != null && dto.getStatus() != previousStatus) {
            ComplaintUpdate update = new ComplaintUpdate();
            update.setComplaint(saved);
            update.setPreviousStatus(previousStatus);
            update.setNewStatus(saved.getStatus());
            update.setRemarks(dto.getResolutionNote());
            update.setUpdatedBy(saved.getAssignedOfficer() != null ? saved.getAssignedOfficer() : saved.getSubmittedBy());
            complaintUpdateRepository.save(update);
            notificationService.notifyComplaintStatus(saved);
        }

        return saved;
    }

    @Override
    public Issue resolveAndNotify(Long id, String resolutionNote) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));
        issue.setStatus(IssueStatus.RESOLVED);
        issue.setResolutionNote(resolutionNote);
        Issue saved = issueRepository.save(issue);

        ComplaintUpdate update = new ComplaintUpdate();
        update.setComplaint(saved);
        update.setPreviousStatus(IssueStatus.IN_PROGRESS);
        update.setNewStatus(IssueStatus.RESOLVED);
        update.setRemarks(resolutionNote);
        update.setUpdatedBy(saved.getAssignedOfficer() != null ? saved.getAssignedOfficer() : saved.getSubmittedBy());
        complaintUpdateRepository.save(update);

        // Attempt email notification (gracefully skipped if mail not configured)
        String recipientEmail = issue.getContactEmail();
        if (recipientEmail == null && issue.getSubmittedBy() != null) {
            recipientEmail = issue.getSubmittedBy().getEmail();
        }
        if (recipientEmail != null) {
            emailService.sendResolutionNotification(recipientEmail, saved);
        }
        notificationService.notifyComplaintStatus(saved);

        return saved;
    }

    @Override
    public Issue assignToOfficer(Long issueId, Long officerUserId) {
        User officer = userRepository.findById(officerUserId)
                .orElseThrow(() -> new RuntimeException("Officer not found: " + officerUserId));
        if (!"OFFICER".equalsIgnoreCase(officer.getRole())) {
            throw new RuntimeException("User is not an officer");
        }

        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));
        issue.setAssignedOfficer(officer);
        issue.setAssignedTo(officer.getFullName());
        if (issue.getStatus() == IssueStatus.PENDING) {
            issue.setStatus(IssueStatus.IN_PROGRESS);
        }
        Issue saved = issueRepository.save(issue);
        notificationService.notifyComplaintAssignment(saved);
        return saved;
    }

    @Override
    public long voteOnIssue(Long issueId, Long voterUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + issueId));
        User voter = userRepository.findById(voterUserId)
                .orElseThrow(() -> new RuntimeException("Voter not found: " + voterUserId));

        voteRepository.findByVoterAndComplaint(voter, issue)
                .ifPresentOrElse(
                        voteRepository::delete,
                        () -> {
                            Vote vote = new Vote();
                            vote.setComplaint(issue);
                            vote.setVoter(voter);
                            voteRepository.save(vote);
                        }
                );

        return voteRepository.countByComplaint(issue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> getAssignedIssues(User officer) {
        return issueRepository.findByAssignedOfficerOrderByCreatedAtDesc(officer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Issue> getIssuesByStatus(IssueStatus status) {
        return issueRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() { return issueRepository.countAll(); }

    @Override
    @Transactional(readOnly = true)
    public long countPending() { return issueRepository.countByStatus(IssueStatus.PENDING); }

    @Override
    @Transactional(readOnly = true)
    public long countInProgress() { return issueRepository.countByStatus(IssueStatus.IN_PROGRESS); }

    @Override
    @Transactional(readOnly = true)
    public long countResolved() { return issueRepository.countByStatus(IssueStatus.RESOLVED); }
}
