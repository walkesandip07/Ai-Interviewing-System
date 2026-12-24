package com.example.AIS.repository;

import com.example.AIS.entity.TCSQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TCSQuestionRepository extends JpaRepository<TCSQuestion, Long> {

    // Fetch questions matching category ignoring case
    List<TCSQuestion> findByCategoryIgnoreCase(String category);

    // Fetch questions matching both category and sub-category ignoring case
    List<TCSQuestion> findByCategoryIgnoreCaseAndSubCategoryIgnoreCase(String category, String subCategory);

    // Get distinct list of sub-categories for a given category
    @Query("SELECT DISTINCT q.subCategory FROM TCSQuestion q WHERE LOWER(q.category) = LOWER(:category)")
    List<String> findDistinctSubCategoriesByCategory(@Param("category") String category);
}