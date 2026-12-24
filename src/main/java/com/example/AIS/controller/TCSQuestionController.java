package com.example.AIS.controller;

import com.example.AIS.entity.TCSQuestion;
import com.example.AIS.service.TCSQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tcs-questions")
@CrossOrigin(origins = "*")
public class TCSQuestionController {

    @Autowired
    private TCSQuestionService service;

    // GET /api/tcs-questions?category=TCS_PYQ&subCategory=Java&count=10
    @GetMapping
    public ResponseEntity<List<TCSQuestion>> getInterviewQuestions(
            @RequestParam(defaultValue = "ALL") String category,
            @RequestParam(required = false, defaultValue = "ALL") String subCategory,
            @RequestParam(defaultValue = "10") int count) {

        List<TCSQuestion> questions = service.getRandomQuestions(category, subCategory, count);
        return ResponseEntity.ok(questions);
    }

    // GET /api/tcs-questions/subcategories?category=TCS_PYQ
    @GetMapping("/subcategories")
    public ResponseEntity<List<String>> getSubCategories(@RequestParam String category) {
        List<String> subCategories = service.getSubCategories(category);
        return ResponseEntity.ok(subCategories);
    }
}