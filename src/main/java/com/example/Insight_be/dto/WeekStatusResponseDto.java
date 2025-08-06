package com.example.Insight_be.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class WeekStatusResponseDto {
    private Map<String, Boolean> weekStatus;
}
