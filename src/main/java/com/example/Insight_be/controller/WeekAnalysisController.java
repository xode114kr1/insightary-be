package com.example.Insight_be.controller;

import com.example.Insight_be.config.JwtUtil;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.domain.WeekAnalysis;
import com.example.Insight_be.dto.WeekAnalysisResponseDto;
import com.example.Insight_be.repository.UserRepository;
import com.example.Insight_be.repository.WeekAnalysisRepository;
import com.example.Insight_be.service.WeekAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class WeekAnalysisController {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final WeekAnalysisRepository weekAnalysisRepository;
    private final WeekAnalysisService weekAnalysisService;

    @GetMapping("/weekly")
    public ResponseEntity<WeekAnalysisResponseDto> getWeekAnalysis(
            @RequestHeader("Authorization") String token,
            @RequestParam("date") String date
    ) {
        try {
            WeekAnalysisResponseDto response = weekAnalysisService.getWeekAnalysis(token, date);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace(); // or 로그 처리
            return ResponseEntity.status(500).body(null);
        }
    }
}
