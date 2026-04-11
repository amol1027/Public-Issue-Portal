package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.OfficerProfile;
import com.example.Public.Issue.Portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OfficerProfileRepository extends JpaRepository<OfficerProfile, Long> {
    Optional<OfficerProfile> findByUser(User user);
}
