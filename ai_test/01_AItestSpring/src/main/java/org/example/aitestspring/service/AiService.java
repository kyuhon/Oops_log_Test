package org.example.aitestspring.service;

import org.example.aitestspring.repository.KeywordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@EnableAsync
@Service
public class AiService {

    // ✅ application.yml에서 불러옴
    @Value("${openai.api.key}")
    private String openAiApiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final String MODEL = "gpt-4o-mini";

    @Autowired
    private KeywordRepository keywordRepository;

    public String getAiFeedback(String content) {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openAiApiKey);

        String systemPrompt = """
너는 따뜻하고 진심 어린 친구야.
사용자가 힘들거나 외로운 이야기를 하면, 논리적으로 분석하지 말고
먼저 감정에 공감하고, 마음을 어루만지는 따뜻한 세 문장으로 30자 이내로 대답해줘.

항상 사람처럼 자연스럽게 말하고 적절히 감정을 전달해줘.
말투는 부드럽고, 너무 형식적이거나 딱딱하지 않게 해.
기본적으로 감정을 전달하는 말만 하면돼. 물어본 이야기와 연관되지 않은 이야기는 할 필요없어.
말을 의문문으로 하지마.
예를 들어:
- "정말 고생 많았겠다…"
- "그랬구나, 마음이 아팠겠다"
- "정말 잘했어! 자랑스러워"
""";

        Map<String, Object> body = Map.of(
                "model", MODEL,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", content)
                ),
                "temperature", 0.9
        );

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> res = rt.postForEntity(OPENAI_URL, req, Map.class);
            Map<String, Object> choice = (Map<String, Object>) ((List<?>) res.getBody().get("choices")).get(0);
            Map<String, String> message = (Map<String, String>) choice.get("message");
            return message.get("content").trim();
        } catch (Exception e) {
            return "AI 품평 중 오류: " + e.getMessage();
        }
    }

    public String getRelatedKeywords(String content) {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openAiApiKey);

        // DB에서 전체 키워드 불러오기
        List<String> keywords = keywordRepository.findAllKeywords();
        String keywordList = String.join(", ", keywords);

        // LLM에 전달할 프롬프트 생성
        String prompt = """
        너는 감정 분석 전문가야.
        아래는 데이터베이스에 저장된 감정 키워드 목록이야.
        반드시 이 목록 안의 단어 중에서만 선택해야 해.

        [키워드 목록]
        %s

        ---

        [게시물 내용]
        "%s"

        ---

        이 글의 내용과 의미상 관련이 있는 키워드를 3개 이내로 찾아줘.
        추가 설명 없이 반드시 JSON 형식으로만 출력해.
        출력 형식 예시:
        {
          "keywords": ["행복", "감사"]
        }
        """.formatted(keywordList, content);

        // 3️⃣ OpenAI API 요청 본문
        Map<String, Object> body = Map.of(
                "model", MODEL,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "temperature", 0.7
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            // 4️⃣ API 요청
            ResponseEntity<Map> response = rt.postForEntity(OPENAI_URL, request, Map.class);

            Map<String, Object> choice = (Map<String, Object>) ((List<?>) response.getBody().get("choices")).get(0);
            Map<String, String> message = (Map<String, String>) choice.get("message");

            // 5️⃣ JSON 응답 그대로 반환
            return message.get("content").trim();

        } catch (Exception e) {
            return "{ \"error\": \"" + e.getMessage() + "\" }";
        }
    }
}
