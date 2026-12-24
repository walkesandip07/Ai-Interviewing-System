package com.example.AIS.controller;

import com.example.AIS.entity.InterviewQuestion;
import com.example.AIS.repository.InterviewQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interview-questions")
@CrossOrigin(origins = "*")
public class InterviewQuestionController {

    @Autowired
    private InterviewQuestionRepository questionRepository;

    @GetMapping
    public ResponseEntity<List<InterviewQuestion>> getQuestions(@RequestParam(required = false) String category) {
        if (category == null || category.trim().isEmpty() || "All".equalsIgnoreCase(category)) {
            return ResponseEntity.ok(questionRepository.findAll());
        }
        return ResponseEntity.ok(questionRepository.findByCategoryIgnoreCase(category.trim()));
    }
}