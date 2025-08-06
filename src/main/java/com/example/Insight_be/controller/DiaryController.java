package com.example.Insight_be.controller;

import com.example.Insight_be.config.JwtUtil;
import com.example.Insight_be.domain.User;
import com.example.Insight_be.dto.DiaryRequestDto;
import com.example.Insight_be.dto.DiaryResponseDto;
import com.example.Insight_be.dto.QuestionResponseDto;
import com.example.Insight_be.dto.WeekStatusResponseDto;
import com.example.Insight_be.repository.DiaryRepository;
import com.example.Insight_be.repository.UserRepository;
import com.example.Insight_be.service.DiaryService;
import com.example.Insight_be.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/diary")
public class DiaryController {

    private final GeminiService geminiService;
    private final DiaryService diaryService;

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final DiaryRepository diaryRepository;

    @GetMapping
    public ResponseEntity<DiaryResponseDto> findByUserAndWrittenDate(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @RequestHeader("Authorization") String token) {
        String email = JwtUtil.getEmailFromToken(token.replace("Bearer ", ""));
        DiaryResponseDto diary = diaryService.findByUserAndWrittenDate(email, date);
        return ResponseEntity.ok(diary);
    }

    @GetMapping("/question")
    public ResponseEntity<QuestionResponseDto> getQuestion() {
        String question = geminiService.generateQuestionForUser();
        return ResponseEntity.ok(new QuestionResponseDto(question));
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveDiary(@RequestBody DiaryRequestDto dto, @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        diaryService.saveDiary(token, dto);
        return ResponseEntity.ok("다이어리 저장 완료");
    }

    @GetMapping("/week-status")
    public ResponseEntity<WeekStatusResponseDto> getWeekStatus(@RequestHeader("Authorization") String token) {
        WeekStatusResponseDto response = diaryService.getWeekStatus(token);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/count")
    public ResponseEntity<Map<String, Integer>> getDiaryCount(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.getEmailFromToken(token.replace("Bearer ", ""));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음"));

        int count = diaryRepository.countByUser(user);
        return ResponseEntity.ok(Map.of("count", count));
    }
}
