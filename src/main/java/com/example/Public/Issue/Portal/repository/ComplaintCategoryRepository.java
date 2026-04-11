package com.example.Public.Issue.Portal.repository;

import com.example.Public.Issue.Portal.model.ComplaintCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintCategoryRepository extends JpaRepository<ComplaintCategory, Long> {
    Optional<ComplaintCategory> findByNameIgnoreCase(String name);
    List<ComplaintCategory> findByActiveTrueOrderByNameAsc();
}
