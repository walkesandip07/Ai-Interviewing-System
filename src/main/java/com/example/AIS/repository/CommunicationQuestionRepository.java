package com.example.AIS.repository;



import com.example.AIS.entity.CommunicationQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunicationQuestionRepository extends JpaRepository<CommunicationQuestion, Long> {

    @Query(value = "SELECT * FROM communication_practice_questions WHERE domain = :domain ORDER BY RAND() LIMIT :limit", nativeQuery = true)
    List<CommunicationQuestion> findRandomQuestionsByDomain(@Param("domain") String domain, @Param("limit") int limit);
}