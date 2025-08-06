package com.example.Insight_be.dto;

public class QuestionResponseDto {
    private String question;

    public QuestionResponseDto(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }
}

