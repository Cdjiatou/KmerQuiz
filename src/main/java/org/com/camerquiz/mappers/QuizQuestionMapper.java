package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.QuizQuestionRequestDTO;
import org.com.camerquiz.dto.response.QuizQuestionResponseDTO;
import org.com.camerquiz.entities.QuizQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface QuizQuestionMapper {

    @Mapping(target = "idQuiz", source = "idQuizQuestion.idQuiz")
    @Mapping(target = "idQuestion", source = "idQuizQuestion.idQuestion")
    QuizQuestionResponseDTO toDTO(QuizQuestion quizQuestion);

    @Mapping(target = "idQuizQuestion.idQuiz", source = "idQuiz")
    @Mapping(target = "idQuizQuestion.idQuestion", source = "idQuestion")
    @Mapping(target = "quiz", ignore = true)
    @Mapping(target = "question", ignore = true)
    QuizQuestion toEntity(QuizQuestionRequestDTO quizQuestionRequestDTO);

    List<QuizQuestionResponseDTO> toDTOList(List<QuizQuestion> quizQuestions);

    List<QuizQuestion> toEntityList(List<QuizQuestionRequestDTO> quizQuestions);
}
