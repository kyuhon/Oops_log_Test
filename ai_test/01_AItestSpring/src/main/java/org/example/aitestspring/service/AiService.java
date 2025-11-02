package org.example.aitestspring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@EnableAsync
@Service
public class AiService {

    // 필요시 yml로 뺄 수 있음
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL = "gemma:2b"; // 설치한 모델명과 일치해야 함

    @Async
    public CompletableFuture<String> getAiFeedbackAsync(String content) {
        return CompletableFuture.completedFuture(getAiFeedback(content));
    }

    public String getAiFeedback(String content) {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt = """
너는 따뜻하고 진심 어린 친구야.
사용자가 힘들거나 외로운 이야기를 하면, 논리적으로 분석하지 말고
먼저 감정에 공감하고, 마음을 어루만지는 따뜻한 한 문장으로 10자 이내로 대답해줘.

항상 사람처럼 자연스럽게 말하고 적절히 감정을 전달해줘.
말투는 부드럽고, 너무 형식적이거나 딱딱하지 않게 해.
기본적으로 감정을 전달하는 말만 하면돼 물어본 이야기와 연관되지 않은 이야기는 할 필요없어
말을 의문문으로 하지마
예를 들어:
- "정말 고생 많았겠다…"
- "그랬구나, 마음이 아팠겠다 "
- "정말 잘했어! 자랑스러워 "
"""  + content;

        Map<String, Object> body = Map.of(
                "model", MODEL,
                "prompt", prompt,
                "stream", false,
                "options", Map.of(
                        "temperature", 0.9,
                        "top_p", 0.9
                )
        );

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<Map> res = rt.postForEntity(OLLAMA_URL, req, Map.class);
            Object response = res.getBody().get("response"); // Ollama는 "response" 필드에 텍스트
            return response != null ? response.toString().trim() : "AI 응답이 비어 있습니다.";
        } catch (Exception e) {
            return "AI 품평 중 오류: " + e.getMessage();
        }
    }
}

