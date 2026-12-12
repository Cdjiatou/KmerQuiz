package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.ResponseRequestDTO;
import org.com.camerquiz.dto.response.ResponseResponseDTO;
import org.com.camerquiz.entities.Response;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ResponseMapper {

    @Mapping(target = "idQuestion", source = "question.idQuestion")
    @Mapping(target = "isCorrect", source = "correct")
    ResponseResponseDTO toDTO(Response response);

    @Mapping(target = "idResponse", ignore = true)
    @Mapping(target = "question.idQuestion", source = "questionId")
    @Mapping(target = "labelresponse", ignore = true)
    @Mapping(target = "correct", ignore = true)
    Response toEntity(ResponseRequestDTO responseRequestDTO);

    List<ResponseResponseDTO> toDTOList(List<Response> responses);

    List<Response> toEntityList(List<ResponseRequestDTO> responses);
}
