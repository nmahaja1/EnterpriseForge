
package com.example.ordermanagement.controller;

import com.example.ordermanagement.service.KnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeBaseController(
            KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @PostMapping("/load")
    public Map<String, Object> loadDocuments() throws IOException {
        int count = knowledgeBaseService.loadKnowledgeDocuments();

        return Map.of(
                "message", "Knowledge documents loaded successfully",
                "documentsLoaded", count
        );
    }

    @GetMapping("/search")
    public List<Map<String, Object>> searchDocuments(
            @RequestParam String question) {

        return knowledgeBaseService.searchKnowledge(question)
                .stream()
                .map(document -> Map.<String, Object>of(
                        "content", document.getText(),
                        "metadata", document.getMetadata()
                ))
                .toList();
    }

    @GetMapping("/ask")
    public Map<String, Object> askQuestion(
            @RequestParam String question) {

        String answer =
                knowledgeBaseService.answerQuestion(question);

        return Map.of(
                "question", question,
                "answer", answer
        );
    }
}