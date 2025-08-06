package com.example.Insight_be.controller;

import com.example.Insight_be.dto.AnalysisResponseDto;
import com.example.Insight_be.dto.DiaryRequestDto;
import com.example.Insight_be.service.AnalysisService;
import com.example.Insight_be.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final GeminiService geminiService;
    private final AnalysisService analysisService;

    @PostMapping("/analyze") // 예시용 endpoint
    public ResponseEntity<String> analyze(@RequestBody DiaryRequestDto dto) {
        String geminiResult = geminiService.analyzeDiary(
                dto.getContent(),
                dto.getQuestion(),
                dto.getAnswer(),
                dto.getMood()
        );
        return ResponseEntity.ok(geminiResult);
    }


    @PostMapping("/refresh")
    public ResponseEntity<AnalysisResponseDto> updateAnalysis(
            @RequestHeader("Authorization") String bearerToken
    ) {
        String token = bearerToken.replace("Bearer ", "");
        return ResponseEntity.ok(analysisService.updateAnalysis(token));
    }

    @GetMapping
    public ResponseEntity<AnalysisResponseDto> getAnalysis(
            @RequestHeader("Authorization") String bearerToken
    ) {
        String token = bearerToken.replace("Bearer ", "");
        return ResponseEntity.ok(analysisService.getAnalysis(token));
    }
}