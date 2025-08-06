package com.example.Insight_be.service;

import com.example.Insight_be.domain.Diary;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public GeminiService(@Value("${gemini.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent")
                .build();
    }


    public String[] analyzeWeeklyDiariesWithShortSummary(List<Diary> diaries) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("다음은 한 사용자의 이번 주 일기입니다.\n");
        prompt.append("각 일기에는 질문, 답변, 감정, 일기 내용이 포함되어 있습니다.\n\n");

        for (Diary diary : diaries) {
            prompt.append("🟨 질문: ").append(diary.getQuestion()).append("\n");
            prompt.append("🟩 답변: ").append(diary.getAnswer()).append("\n");
            prompt.append("💬 일기 내용: ").append(diary.getContent()).append("\n");
            prompt.append("💖 기분: ").append(diary.getMood()).append("\n");
            prompt.append("------\n");
        }

        prompt.append("""
    
            아래 두 가지를 각각 알려줘.
            1. 이번 주의 감정 상태를 한 문장으로 요약해줘.  
            2. 전체 일기를 종합적으로 분석해서 성격적 성향이나 감정 흐름을 자세히 설명해줘.
            형식은 다음과 같이 써줘:
            
            감정 요약: (한 문장)
            전체 분석: (긴 문단)
        """);

        String fullResponse = analyzeRawPrompt(prompt.toString());

        // ✅ 파싱
        String shortSummary = "";
        String summary = "";

        if (fullResponse.contains("감정 요약:") && fullResponse.contains("전체 분석:")) {
            shortSummary = fullResponse.split("감정 요약:")[1].split("전체 분석:")[0].trim();
            summary = fullResponse.split("전체 분석:")[1].trim();
        } else {
            summary = fullResponse; // fallback
        }

        return new String[]{shortSummary, summary};
    }


    public String analyzeDiary(String content, String question, String answer, String mood) {
        String prompt = """
        아래는 한 사용자가 작성한 일기입니다.

        🟨 질문: %s
        🟩 답변: %s
        💬 일기 내용: %s
        💖 기분: %s

        위 내용을 바탕으로 이 사람의 감정 상태나 성격적인 특징을 간결하게 요약해줘.
        너무 길지 않게, 핵심적으로만.
        """.formatted(question, answer, content, mood);

        String requestBody = """
        {
          "contents": [
            {
              "parts": [
                { "text": "%s" }
              ]
            }
          ]
        }
        """.formatted(prompt);

        try {
            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String summaryText = root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            return summaryText;

        } catch (Exception e) {
            return "Gemini 분석 실패: " + e.getMessage();
        }
    }

    private String analyzeRawPrompt(String prompt) {
        String requestBody = """
        {
          "contents": [
            {
              "parts": [
                { "text": "%s" }
              ]
            }
          ]
        }
        """.formatted(prompt);

        try {
            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            return "Gemini 분석 실패: " + e.getMessage();
        }
    }

    public String generateQuestionForUser() {
        String[] categories = {
                "대인관계", "감정 표현", "스트레스 반응", "의사결정 방식", "자기 성찰", "미래에 대한 태도", "일상 습관", "행동 성향", "갈등 해결 방식", "협업 스타일",
                "시간 관리", "자기 동기 부여 방식", "실패에 대한 태도", "성취에 대한 욕구", "리더십 스타일", "타인의 시선에 대한 민감도", "위기 상황 대처", "루틴 유지 능력",
                "감정 조절 능력", "의존성 혹은 독립성", "새로운 환경 적응력", "자신감 수준", "목표 설정 및 계획 습관", "과거 경험에 대한 회고", "불안 또는 긴장 상황 반응",
                "피드백 수용 태도", "기억에 남는 대화","혼자 있는 시간 활용", "가치관 우선순위", "행복의 기준"
        };
        String randomCategory = categories[new Random().nextInt(categories.length)];

        String prompt = String.format(
                "\"%s\" 주제와 관련된 성격이나 성향을 파악할 수 있는 질문 하나만 만들어줘. 부가적인 설명 없이 질문 문장만 줘.",
                randomCategory
        );

        JSONObject generationConfig = new JSONObject()
                .put("temperature", 0.9);  // 다양성을 위한 핵심 파라미터

        JSONObject requestBody = new JSONObject()
                .put("contents", new JSONArray().put(
                        new JSONObject().put("parts", new JSONArray().put(
                                new JSONObject().put("text", prompt)
                        ))
                ))
                .put("generationConfig", generationConfig);

        try {
            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                    .bodyValue(requestBody.toString())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            return root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            return "질문 생성 실패: " + e.getMessage();
        }
    }

    public String[] analyzeOverallPersonality(List<String> weeklySummaries) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("다음은 사용자의 최근 10주간 감정 및 성향 분석 내용입니다.\n\n");

        int week = 1;
        for (String summary : weeklySummaries) {
            // 👉 여기가 핵심: 각 요약 텍스트를 정리해줍니다
            String cleaned = summary
                    .replaceAll("[\\u0000-\\u001F]", "")  // 제어문자 제거
                    .replaceAll("\\r\\n", "\n")          // 줄바꿈 정리
                    .replaceAll("\"", "”");              // 따옴표 깨짐 방지

            prompt.append("[주 ").append(week).append("]\n")
                    .append(cleaned).append("\n\n");
            week++;
        }
        System.out.println("📦 최종 prompt:\n" + prompt.toString());
        System.out.println("📏 prompt 길이: " + prompt.length());

        prompt.append("""
위 내용을 바탕으로 이 사용자의 전체적인 성향과 추천 행동을 각각 한 문단으로 분석해줘.

형식은 다음과 같이 써줘:

내 성향: (한 문단)
추천 행동: (한 문단)
""");

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of("text", prompt.toString())
                                )
                        )
                )
        );

        try {
            // 로그로 디버깅 추가
            System.out.println("🚀 Gemini RequestBody:\n" + requestBody);
            System.out.println("📏 Prompt length: " + prompt.length());

            String response = webClient.post()
                    .uri(uriBuilder -> uriBuilder.queryParam("key", apiKey).build())
                    .header("Content-Type", "application/json") // ✅ 명시
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(response);
            String resultText = root.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            // 파싱
            String personality = "";
            String actions = "";

            if (resultText.contains("내 성향:") && resultText.contains("추천 행동:")) {
                personality = resultText.split("내 성향:")[1].split("추천 행동:")[0].trim();
                actions = resultText.split("추천 행동:")[1].trim();
            } else {
                personality = resultText; // fallback
            }

            return new String[]{personality, actions};

        } catch (Exception e) {
            return new String[]{"전체 성향 분석 실패", "에러: " + e.getMessage()};
        }
    }

}

