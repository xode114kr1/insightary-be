package com.example.Insight_be.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "week_analysis")
@Getter
@Setter
@NoArgsConstructor
public class WeekAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDate weekStartDate;

    @Column(columnDefinition = "TEXT")
    private String shortSummary; // 감정 요약

    @Column(columnDefinition = "TEXT")
    private String summary;      // 전체 성향 분석

    private LocalDate createdAt;
}
