package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.IssueStatus;
import com.example.Public.Issue.Portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findBySubmittedByOrderByCreatedAtDesc(User user);

    List<Issue> findByAssignedOfficerOrderByCreatedAtDesc(User assignedOfficer);

    List<Issue> findByStatusOrderByCreatedAtDesc(IssueStatus status);

    List<Issue> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.status = :status")
    long countByStatus(IssueStatus status);

    @Query("SELECT COUNT(i) FROM Issue i")
    long countAll();
}
