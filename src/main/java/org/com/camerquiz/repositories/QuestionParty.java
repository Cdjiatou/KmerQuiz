package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionParty extends JpaRepository<Question, Long> {
}
