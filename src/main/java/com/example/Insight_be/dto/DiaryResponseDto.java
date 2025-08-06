package com.example.Insight_be.dto;

import com.example.Insight_be.domain.Diary;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class DiaryResponseDto {
    private final String content;
    private final String question;
    private final String answer;
    private final String mood;
    private final LocalDate writtenDate;

    public DiaryResponseDto(Diary diary) {
        this.content = diary.getContent();
        this.question = diary.getQuestion();
        this.answer = diary.getAnswer();
        this.mood = diary.getMood();
        this.writtenDate = diary.getWrittenDate();
    }
}
