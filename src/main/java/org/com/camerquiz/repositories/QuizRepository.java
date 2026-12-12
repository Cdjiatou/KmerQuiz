package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findAllByParty_CodeParty(String codeParty);

    List<Quiz> findAllByEndDateQuiz(Date endDateQuiz);
}
