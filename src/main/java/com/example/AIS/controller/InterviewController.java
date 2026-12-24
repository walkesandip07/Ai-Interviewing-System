package com.example.AIS.controller;


import com.example.AIS.entity.TcsInterviewQuestion;
import com.example.AIS.repository.TcsInterviewQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/interview-questions")

public class InterviewController {

    @Autowired
    private TcsInterviewQuestionRepository questionRepository;

    @GetMapping("/custom-questions")
    public List<TcsInterviewQuestion> getCustomQuestions(
            @RequestParam(defaultValue = "ALL") String category,
            @RequestParam(defaultValue = "5") int count) {

        if ("ALL".equalsIgnoreCase(category)) {
            return questionRepository.findRandomQuestions(count);
        } else {
            return questionRepository.findRandomByCategory(category, count);
        }
    }

    @PostMapping("/evaluate")
    public Map<String, Object> evaluateAnswer(@RequestBody Map<String, String> payload) {
        String answer = payload.getOrDefault("userAnswer", "");
        int wordCount = answer.trim().isEmpty() ? 0 : answer.trim().split("\\s+").length;

        int score = 2;
        if (wordCount > 25) score = 9;
        else if (wordCount > 15) score = 8;
        else if (wordCount > 8) score = 6;
        else if (wordCount > 3) score = 4;

        Map<String, Object> response = new HashMap<>();
        response.put("score", score);
        response.put("feedback", "Evaluated answer based on content depth.");
        response.put("suggestions", "Try incorporating specific technical terms.");
        return response;
    }

    @PostMapping("/final-report")
    public Map<String, Object> generateFinalReport(@RequestBody List<Map<String, Object>> sessionHistory) {
        int totalScore = 0;
        for (Map<String, Object> item : sessionHistory) {
            Object s = item.get("score");
            if (s instanceof Number) {
                totalScore += ((Number) s).intValue();
            }
        }
        double avg = sessionHistory.isEmpty() ? 0 : (double) totalScore / sessionHistory.size();

        Map<String, Object> report = new HashMap<>();
        report.put("overallScore", avg);
        report.put("technicalScore", Math.min(10, Math.max(1, (int) avg + 1)));
        report.put("communicationScore", Math.min(10, Math.max(1, (int) avg)));
        report.put("problemSolvingScore", Math.min(10, Math.max(1, (int) avg - 1)));
        report.put("strengths", "Demonstrated foundational understanding.");
        report.put("weaknesses", "Could expand more on technical details.");
        report.put("suggestionsForNextTime", "Practice explaining concepts using structured examples.");
        return report;
    }
}