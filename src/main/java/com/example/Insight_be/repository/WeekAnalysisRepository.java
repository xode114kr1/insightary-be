package com.example.Insight_be.repository;

import com.example.Insight_be.domain.User;
import com.example.Insight_be.domain.WeekAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeekAnalysisRepository extends JpaRepository<WeekAnalysis, Long> {
    Optional<WeekAnalysis> findByUserAndWeekStartDate(User user, LocalDate weekStartDate);
    List<WeekAnalysis> findTop10ByUserOrderByCreatedAtDesc(User user);
}
