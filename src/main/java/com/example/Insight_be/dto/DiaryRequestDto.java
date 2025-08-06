package com.example.Insight_be.dto;

import java.time.LocalDate;

public class DiaryRequestDto {

    private String content;
    private String question;
    private String answer;
    private String mood;
    private LocalDate writtenDate;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }
    public LocalDate getWrittenDate() {
        return writtenDate;
    }
    public void setWrittenDate(LocalDate writtenDate) {
        this.writtenDate = writtenDate;
    }
}
