package com.example.AIS.service;

import com.example.AIS.entity.CommunicationQuestion;
import com.example.AIS.repository.CommunicationQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CommunicationService {

    @Autowired
    private CommunicationQuestionRepository repository;

    private final Set<String> technicalKeywords = Set.of(
            "java", "spring", "boot", "sql", "database", "jpa", "hibernate", "class", "object",
            "interface", "array", "list", "map", "index", "query", "injection", "dependency",
            "api", "rest", "microservices", "thread", "stream", "exception", "override"
    );

    private final List<String> fillerWords = List.of("um", "uh", "like", "you know", "basically", "actually", "so");

    // Fetch randomized questions from MySQL DB
    public List<String> getRandomQuestions(String domain, int count) {
        List<CommunicationQuestion> questions = repository.findRandomQuestionsByDomain(domain, count);
        return questions.stream().map(CommunicationQuestion::getQuestionText).toList();
    }

    // Evaluation Logic
    public Map<String, Object> evaluateSpeech(String domain, String transcript) {
        Map<String, Object> result = new HashMap<>();

        if (transcript == null || transcript.isBlank()) {
            result.put("clarityScore", "0.0");
            result.put("grammarFeedback", "No speech detected.");
            result.put("technicalFeedback", "Incomplete response.");
            return result;
        }

        String textLower = transcript.toLowerCase();
        String[] words = textLower.split("\\s+");
        int wordCount = words.length;

        int fillerCount = 0;
        for (String filler : fillerWords) {
            if (textLower.contains(filler)) fillerCount++;
        }

        int relevantKeywordHits = 0;
        if ("Technical".equalsIgnoreCase(domain)) {
            for (String word : words) {
                if (technicalKeywords.contains(word)) relevantKeywordHits++;
            }
        }

        double score = 5.0;
        if (wordCount >= 15 && wordCount <= 60) score += 2.5;
        else if (wordCount > 60) score += 1.5;

        if (fillerCount == 0) score += 1.5;
        else score -= (fillerCount * 0.5);

        if ("Technical".equalsIgnoreCase(domain) && relevantKeywordHits >= 2) {
            score += 1.0;
        }

        double finalScore = Math.max(1.0, Math.min(10.0, score));

        String fluencyMsg = fillerCount == 0
                ? "Excellent smooth delivery with no filler words."
                : "Detected " + fillerCount + " filler words. Try maintaining steady pauses instead.";

        String relevanceMsg;
        if ("Technical".equalsIgnoreCase(domain)) {
            relevanceMsg = relevantKeywordHits >= 2
                    ? "Good technical terminology used (" + relevantKeywordHits + " domain keywords detected)."
                    : "Try incorporating specific technical terms related to Java, SQL, or Spring.";
        } else {
            relevanceMsg = wordCount > 20
                    ? "Comprehensive structure and clear narrative style."
                    : "Response is brief. Expand with concrete examples from past experience.";
        }

        result.put("clarityScore", String.format("%.1f", finalScore));
        result.put("grammarFeedback", fluencyMsg);
        result.put("technicalFeedback", relevanceMsg);

        return result;
    }
}