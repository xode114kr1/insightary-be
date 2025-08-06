package com.example.Insight_be.dto;

import com.example.Insight_be.domain.Analysis;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AnalysisResponseDto {
    private Long id;
    private String personalitySummary;
    private String recommendedActions;
    private LocalDateTime createdAt;

    public static AnalysisResponseDto from(Analysis analysis) {
        return new AnalysisResponseDto(
                analysis.getId(),
                analysis.getPersonalitySummary(),
                analysis.getRecommendedActions(),
                analysis.getCreatedAt()
        );
    }
}
