package com.example.AIS.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tcs_interview_questions")
public class TCSQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category", nullable = false)
    private String category; // e.g., 'TCS_PYQ', 'Technical', 'HR', 'Spring Boot'

    @Column(name = "sub_category")
    private String subCategory; // e.g., 'Java 8', 'MySQL', 'Microservices', 'Behavioral'

    @Column(name = "difficulty")
    private String difficulty; // e.g., 'Easy', 'Medium', 'Hard'

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "ideal_answer_summary", columnDefinition = "TEXT")
    private String idealAnswerSummary;

    // Default Constructor (Required by JPA)
    public TCSQuestion() {
    }

    // Parameterized Constructor
    public TCSQuestion(String category, String subCategory, String difficulty, String questionText, String idealAnswerSummary) {
        this.category = category;
        this.subCategory = subCategory;
        this.difficulty = difficulty;
        this.questionText = questionText;
        this.idealAnswerSummary = idealAnswerSummary;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getIdealAnswerSummary() {
        return idealAnswerSummary;
    }

    public void setIdealAnswerSummary(String idealAnswerSummary) {
        this.idealAnswerSummary = idealAnswerSummary;
    }
}