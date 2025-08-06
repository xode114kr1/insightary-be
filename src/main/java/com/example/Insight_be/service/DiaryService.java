package com.example.Insight_be.service;

import com.example.Insight_be.config.JwtUtil;
import com.example.Insight_be.domain.Diary;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.domain.WeekAnalysis;
import com.example.Insight_be.dto.DiaryRequestDto;
import com.example.Insight_be.dto.DiaryResponseDto;
import com.example.Insight_be.dto.WeekStatusResponseDto;
import com.example.Insight_be.repository.DiaryRepository;
import com.example.Insight_be.repository.UserRepository;
import com.example.Insight_be.repository.WeekAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DiaryService {

    private final UserRepository userRepository;
    private final DiaryRepository diaryRepository;
    private final WeekAnalysisRepository weekAnalysisRepository;
    private final JwtUtil jwtUtil;
    private final GeminiService geminiService;

    public DiaryResponseDto findByUserAndWrittenDate(String email, LocalDate date) {
        User user = userRepository.findByEmail(email).orElseThrow(()->new RuntimeException("User Not Found"));
        Diary diary = diaryRepository.findByUserAndWrittenDate(user, date).orElseThrow(() -> new RuntimeException("Diary not found"));
        return new DiaryResponseDto(diary);
    }

    public void saveDiary(String token, DiaryRequestDto dto) {
        String email = jwtUtil.getEmailFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("유저를 찾을 수 없습니다."));

        LocalDate date = dto.getWrittenDate();

        Diary diary = diaryRepository.findByUserAndWrittenDate(user, date)
                .orElseGet(Diary::new);

        diary.setUser(user);
        diary.setContent(dto.getContent());
        diary.setAnswer(dto.getAnswer());
        diary.setQuestion(dto.getQuestion());
        diary.setMood(dto.getMood());
        diary.setWrittenDate(dto.getWrittenDate());

        diaryRepository.save(diary);

        // 주간 범위 계산
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        LocalDate sunday = date.with(DayOfWeek.SUNDAY);

        List<Diary> weeklyDiaries = diaryRepository.findAllByUserAndWrittenDateBetween(user, monday, sunday);

        if (!weeklyDiaries.isEmpty()) {
            String[] summaries = geminiService.analyzeWeeklyDiariesWithShortSummary(weeklyDiaries);

            WeekAnalysis weekAnalysis = weekAnalysisRepository.findByUserAndWeekStartDate(user, monday)
                    .orElseGet(WeekAnalysis::new);

            weekAnalysis.setUser(user);
            weekAnalysis.setWeekStartDate(monday);
            weekAnalysis.setShortSummary(summaries[0]); // 감정 요약
            weekAnalysis.setSummary(summaries[1]);      // 전체 분석
            weekAnalysis.setCreatedAt(LocalDate.now());

            weekAnalysisRepository.save(weekAnalysis);
        }
    }

    public WeekStatusResponseDto getWeekStatus(String token) {
        try {
            String email = jwtUtil.getEmailFromToken(token.replace("Bearer ", ""));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

            LocalDate today = LocalDate.now();
            LocalDate monday = today.with(DayOfWeek.MONDAY);

            Map<String, Boolean> result = new LinkedHashMap<>();
            for (int i = 0; i < 7; i++) {
                LocalDate date = monday.plusDays(i);
                boolean written = diaryRepository.existsByUserAndWrittenDate(user, date);
                result.put(date.getDayOfWeek().name().toLowerCase().substring(0, 3), written);
            }

            return new WeekStatusResponseDto(result);

        } catch (Exception e) {
            e.printStackTrace(); // 콘솔에 자세한 예외 출력
            throw e;
        }
    }
}
