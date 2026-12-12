package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.entities.Quiz;
import org.com.camerquiz.entities.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {


    User toEntity(UserRequestDTO userRequestDTO);

    UserResponseDTO toDTO(User user);

    List<UserResponseDTO> toDTOList(List<User> users);

    List<User> toEntityList(List<UserRequestDTO> users);

    default Long toQuizId(Quiz quiz) {
        return quiz == null ? null : quiz.getIdQuiz();
    }
}
