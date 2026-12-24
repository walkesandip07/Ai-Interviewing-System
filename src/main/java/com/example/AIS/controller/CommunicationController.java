package com.example.AIS.controller;

import com.example.AIS.service.CommunicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/communication")
@CrossOrigin(origins = "*")
public class CommunicationController {

    @Autowired
    private CommunicationService service;

    // GET /api/communication/questions?domain=HR&count=5
    @GetMapping("/questions")
    public ResponseEntity<List<String>> getQuestions(
            @RequestParam(defaultValue = "Casual") String domain,
            @RequestParam(defaultValue = "5") int count) {
        return ResponseEntity.ok(service.getRandomQuestions(domain, count));
    }

    // POST /api/communication/evaluate
    @PostMapping("/evaluate")
    public ResponseEntity<Map<String, Object>> evaluateSpeech(@RequestBody Map<String, String> payload) {
        String transcript = payload.getOrDefault("transcript", "").trim();
        String domain = payload.getOrDefault("domain", "Casual");

        int clarityScore = calculateScore(transcript);
        String grammarFeedback = getGrammarFeedback(transcript);
        String technicalFeedback = getTechnicalFeedback(transcript, domain);

        Map<String, Object> response = new HashMap<>();
        response.put("clarityScore", clarityScore);
        response.put("grammarFeedback", grammarFeedback);
        response.put("technicalFeedback", technicalFeedback);

        return ResponseEntity.ok(response);
    }

    private int calculateScore(String text) {
        if (text.isEmpty()) return 0;

        int wordCount = text.split("\\s+").length;
        int score = 5; // Base score

        // Word count bonus
        if (wordCount > 30) score += 3;
        else if (wordCount > 15) score += 2;
        else if (wordCount > 5) score += 1;

        // Deduct for filler words (um, uh, like)
        long fillerCount = java.util.Arrays.stream(text.toLowerCase().split("\\s+"))
                .filter(w -> w.equals("um") || w.equals("uh") || w.equals("like"))
                .count();

        score -= (int) fillerCount;

        // Keep score bounded between 1 and 10
        return Math.max(1, Math.min(10, score));
    }

    private String getGrammarFeedback(String text) {
        long fillerCount = java.util.Arrays.stream(text.toLowerCase().split("\\s+"))
                .filter(w -> w.equals("um") || w.equals("uh") || w.equals("like"))
                .count();

        if (fillerCount == 0) {
            return "Excellent flow! No hesitation or filler words detected.";
        } else {
            return "Detected " + fillerCount + " filler word(s) ('um', 'uh', 'like'). Try pacing your speaking to avoid pauses.";
        }
    }

    private String getTechnicalFeedback(String text, String domain) {
        int wordCount = text.split("\\s+").length;
        if (wordCount < 10) {
            return "Response is too brief. Try elaborating further to demonstrate strong communication skills.";
        }
        return "Good length and structure for " + domain + " domain practice.";
    }
}