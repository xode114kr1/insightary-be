package com.example.Insight_be.repository;

import com.example.Insight_be.domain.Diary;
import com.example.Insight_be.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DiaryRepository extends JpaRepository<Diary, Long> {
    List<Diary> findAllByUserAndWrittenDateBetween(User user, LocalDate start, LocalDate end);
    Optional<Diary> findByUserAndWrittenDate(User user, LocalDate writtenDate);
    boolean existsByUserAndWrittenDate(User user, LocalDate date);
    int countByUser(User user);
}
