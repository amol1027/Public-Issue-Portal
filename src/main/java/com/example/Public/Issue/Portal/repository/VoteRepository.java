package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    Optional<Vote> findByVoterAndComplaint(User voter, Issue complaint);
    long countByComplaint(Issue complaint);
}
