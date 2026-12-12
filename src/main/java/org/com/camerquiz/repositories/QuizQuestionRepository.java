package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.IdQuizQuestion;
import org.com.camerquiz.entities.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, IdQuizQuestion> {
}
