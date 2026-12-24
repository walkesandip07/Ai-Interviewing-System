package com.example.AIS.service;

import com.example.AIS.entity.TCSQuestion;
import com.example.AIS.repository.TCSQuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TCSQuestionService {

    @Autowired
    private TCSQuestionRepository repository;

    public List<TCSQuestion> getRandomQuestions(String category, String subCategory, int count) {
        List<TCSQuestion> questions;

        if ("ALL".equalsIgnoreCase(category)) {
            questions = repository.findAll();
        } else if ("ALL".equalsIgnoreCase(subCategory)) {
            questions = repository.findByCategoryIgnoreCase(category);
        } else {
            questions = repository.findByCategoryIgnoreCaseAndSubCategoryIgnoreCase(category, subCategory);
        }

        // Randomize list sequence
        Collections.shuffle(questions);

        // Limit results to requested count
        return questions.stream()
                .limit(count)
                .collect(Collectors.toList());
    }

    public List<String> getSubCategories(String category) {
        return repository.findDistinctSubCategoriesByCategory(category);
    }
}