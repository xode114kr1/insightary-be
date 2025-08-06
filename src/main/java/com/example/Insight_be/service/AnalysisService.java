// service/AnalysisService.java
package com.example.Insight_be.service;

import com.example.Insight_be.domain.Analysis;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.domain.WeekAnalysis;
import com.example.Insight_be.dto.AnalysisResponseDto;
import com.example.Insight_be.repository.AnalysisRepository;
import com.example.Insight_be.repository.UserRepository;
import com.example.Insight_be.repository.WeekAnalysisRepository;
import com.example.Insight_be.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final AnalysisRepository analysisRepository;
    private final WeekAnalysisRepository weekAnalysisRepository;
    private final UserRepository userRepository;
    private final GeminiService geminiService;
    private final JwtUtil jwtUtil;

    public AnalysisResponseDto updateAnalysis(String token) {
        String email = jwtUtil.getEmailFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 존재하지 않습니다."));

        List<WeekAnalysis> recentAnalyses = weekAnalysisRepository.findTop10ByUserOrderByCreatedAtDesc(user);
        List<String> summaries = recentAnalyses.stream()
                .map(WeekAnalysis::getSummary)
                .toList();

        String[] result = geminiService.analyzeOverallPersonality(summaries);
        String personality = result[0];
        String actions = result[1];

        Optional<Analysis> existing = analysisRepository.findByUser(user);

        Analysis analysis = existing.orElseGet(() -> Analysis.builder().user(user).build());
        analysis.setPersonalitySummary(personality);
        analysis.setRecommendedActions(actions);

        Analysis saved = analysisRepository.save(analysis);
        return AnalysisResponseDto.from(saved);
    }

    public AnalysisResponseDto getAnalysis(String token) {
        String email = jwtUtil.getEmailFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 존재하지 않습니다."));

        Analysis analysis = analysisRepository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("분석 결과가 존재하지 않습니다."));

        return AnalysisResponseDto.from(analysis);
    }
}
