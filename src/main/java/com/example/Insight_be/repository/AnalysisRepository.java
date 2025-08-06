package com.example.Insight_be.repository;

import com.example.Insight_be.domain.Analysis;
import com.example.Insight_be.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {
    Optional<Analysis> findByUser(User user);
}
