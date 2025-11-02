package org.example.aitestspring.controller;

import org.example.aitestspring.dto.ReviewRequest;
import org.example.aitestspring.dto.ReviewResponse;
import org.example.aitestspring.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class TestController {

    @Autowired
    private AiService aiService;

    @PostMapping("/api/review")
    public ReviewResponse analyze(@RequestBody ReviewRequest request) {
        String aiResult = aiService.getAiFeedback(request.getContent());
        return new ReviewResponse(aiResult);
    }
}
