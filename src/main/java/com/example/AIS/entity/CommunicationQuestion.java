package com.example.AIS.entity;



import jakarta.persistence.*;

@Entity
@Table(name = "communication_practice_questions")
public class CommunicationQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "domain", nullable = false)
    private String domain;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    public CommunicationQuestion() {}

    public CommunicationQuestion(String domain, String questionText) {
        this.domain = domain;
        this.questionText = questionText;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
}