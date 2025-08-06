package com.example.Insight_be.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WeekAnalysisResponseDto {
    private String shortSummary;
    private String summary;

    public WeekAnalysisResponseDto(String shortSummary, String summary) {
        this.shortSummary = shortSummary;
        this.summary = summary;
    }
}
