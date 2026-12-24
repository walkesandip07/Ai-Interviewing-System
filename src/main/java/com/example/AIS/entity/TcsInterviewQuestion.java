package com.example.AIS.entity ;

import jakarta.persistence.*;

@Entity
@Table(name = "tcs_interview_questions")
public class TcsInterviewQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category;

    @Column(name = "sub_category")
    private String subCategory;

    private String difficulty;

    @Column(name = "question_text", columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "ideal_answer_summary", columnDefinition = "TEXT")
    private String idealAnswerSummary;

    public TcsInterviewQuestion() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSubCategory() { return subCategory; }
    public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getIdealAnswerSummary() { return idealAnswerSummary; }
    public void setIdealAnswerSummary(String idealAnswerSummary) { this.idealAnswerSummary = idealAnswerSummary; }
}