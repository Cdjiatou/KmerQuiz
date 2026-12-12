package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.QuestionRequestDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.entities.Response;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {DifficultyMapper.class, CategoryMapper.class})

public interface QuestionMapper {

    QuestionResponseDTO toDTO(Question question);

    Question toEntity(QuestionRequestDTO questionRequestDTO);

    List<QuestionResponseDTO> toDTOList(List<Question> questions);

    List<Question> toEntityList(List<QuestionRequestDTO> questions);

    default Long toId(Response response) {
        return response == null ? null : response.getIdResponse();
    }
}
