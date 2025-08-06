package com.example.Insight_be.service;

import com.example.Insight_be.config.JwtUtil;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.domain.WeekAnalysis;
import com.example.Insight_be.dto.WeekAnalysisResponseDto;
import com.example.Insight_be.repository.UserRepository;
import com.example.Insight_be.repository.WeekAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class WeekAnalysisService {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final WeekAnalysisRepository weekAnalysisRepository;

    public WeekAnalysisResponseDto getWeekAnalysis(String token, String anyDateStr) {
        String pureToken = token.replace("Bearer ", "").trim();
        String email = jwtUtil.getEmailFromToken(pureToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));

        LocalDate anyDate = LocalDate.parse(anyDateStr);
        LocalDate weekStartDate = anyDate.with(DayOfWeek.MONDAY);

        WeekAnalysis weekAnalysis = weekAnalysisRepository.findByUserAndWeekStartDate(user, weekStartDate)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "해당 주차의 분석이 존재하지 않습니다."
                ));

        return new WeekAnalysisResponseDto(
                weekAnalysis.getShortSummary(),
                weekAnalysis.getSummary()
        );
    }
}
