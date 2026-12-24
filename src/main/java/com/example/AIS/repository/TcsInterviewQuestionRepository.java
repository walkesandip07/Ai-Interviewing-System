package com.example.AIS.repository;


import com.example.AIS.entity.TcsInterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TcsInterviewQuestionRepository extends JpaRepository<TcsInterviewQuestion, Long> {

    @Query(value = "SELECT * FROM tcs_interview_questions ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<TcsInterviewQuestion> findRandomQuestions(@Param("count") int count);

    @Query(value = "SELECT * FROM tcs_interview_questions WHERE category = :category ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<TcsInterviewQuestion> findRandomByCategory(@Param("category") String category, @Param("count") int count);


}