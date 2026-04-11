package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.AdminProfile;
import com.example.Public.Issue.Portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminProfileRepository extends JpaRepository<AdminProfile, Long> {
    Optional<AdminProfile> findByUser(User user);
}
