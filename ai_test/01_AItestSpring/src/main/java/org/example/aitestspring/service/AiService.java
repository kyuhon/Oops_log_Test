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
    private static final String MODEL = "gemma:2b"; // 설치한 모델명과 일치해야 함

    public String getAiFeedback(String content) {
        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt = """
너는 따뜻하고 감정적인 AI 친구야.
사용자가 힘들거나 슬픈 이야기를 하면, 마치 친구처럼 다정하게 공감의 말을 해줘.
기쁜일이 있으면 친구처럼 다정하게 칭찬을해줘
논리적인 설명은 절대 하지 말고, 감정과 마음을 담아 한 문장으로 대답해줘.
예시:
- "정말 많이 놀랐겠다... 괜찮아?"
- "그랬구나, 마음이 아프겠다."
- "넘어졌을 때 정말 아팠겠다 ㅠㅠ"
- "정말 잘했어!!"

사용자의 글:
"""  + content;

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

