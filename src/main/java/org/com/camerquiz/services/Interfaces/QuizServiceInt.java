package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.QuizRequestDTO;

import org.com.camerquiz.dto.response.QuizResponseDTO;

import org.com.camerquiz.dto.response.QuizQuestionResponseDTO;


import java.util.Date;
import java.util.List;


public interface QuizServiceInt {



    QuizResponseDTO createQuiz(QuizRequestDTO quizRequestDTO, String idUser);



    QuizResponseDTO getQuizById(long idQuiz);




    QuizResponseDTO updateQuiz(long idQuiz, QuizRequestDTO quizRequestDTO);




    List<QuizResponseDTO> findAll();



    List <QuizRequestDTO> findAllByEndDate(Date endDateQuiz);




    List<QuizResponseDTO> findByUser(String idUser);



    void deleteQuiz(long idQuiz);



    QuizResponseDTO validateQuiz(long idQuiz);



    List<QuizQuestionResponseDTO> getQuestions(long idQuiz);
}
