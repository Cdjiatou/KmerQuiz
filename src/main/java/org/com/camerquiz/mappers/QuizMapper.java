package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.entities.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface QuizMapper {

    @Mapping(target = "durationGame", source = "durationGame")


    @Mapping(target = "isValidatedQuiz", source = "validatedQuiz")

    @Mapping(target = "codeParty", source = "party.codeParty")

    QuizResponseDTO toDTO(Quiz quiz);



    Quiz toEntity(QuizRequestDTO quizRequestDTO);

    List<QuizResponseDTO> toDTOList(List<Quiz> quizzes);

    List<Quiz> toEntityList(List<QuizRequestDTO> quizzes);
}
