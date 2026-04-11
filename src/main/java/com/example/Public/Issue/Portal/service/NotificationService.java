package com.example.Public.Issue.Portal.service;

import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.Notification;
import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void notifyComplaintStatus(Issue issue) {
        if (issue.getSubmittedBy() == null) {
            return;
        }
        create(issue.getSubmittedBy(), issue,
                "Complaint status updated",
                "Your complaint #" + issue.getId() + " is now " + issue.getStatus() + ".");
    }

    public void notifyComplaintAssignment(Issue issue) {
        if (issue.getSubmittedBy() == null || issue.getAssignedOfficer() == null) {
            return;
        }
        create(issue.getSubmittedBy(), issue,
                "Complaint assigned",
                "Your complaint #" + issue.getId() + " has been assigned to officer " + issue.getAssignedOfficer().getFullName() + ".");
    }

    public List<Notification> getForUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public long unreadCount(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    public void markAsRead(Long id, User user) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot update this notification");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private void create(User user, Issue issue, String title, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setComplaint(issue);
        notification.setTitle(title);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}
