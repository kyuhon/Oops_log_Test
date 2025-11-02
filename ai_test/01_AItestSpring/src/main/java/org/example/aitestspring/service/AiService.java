package org.example.aitestspring.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    // 필요시 yml로 뺄 수 있음
    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL = "llama3.1"; // 설치한 모델명과 일치해야 함

    public String getAiFeedback(String content) {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt = "너는 글 품평 비평가야. 다음 글의 개선점을 한 문장으로 20자 이내로 말해줘:\n\n" + content;

        Map<String, Object> body = Map.of(
                "model", MODEL,
                "prompt", prompt,
                "stream", false // 한 번에 받기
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

