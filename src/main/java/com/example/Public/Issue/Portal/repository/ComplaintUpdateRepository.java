package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.ComplaintUpdate;
import com.example.Public.Issue.Portal.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintUpdateRepository extends JpaRepository<ComplaintUpdate, Long> {
    List<ComplaintUpdate> findByComplaintOrderByCreatedAtDesc(Issue complaint);
}
