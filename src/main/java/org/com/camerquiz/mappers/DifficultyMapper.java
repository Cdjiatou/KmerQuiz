package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.DifficultyRequestDTO;
import org.com.camerquiz.dto.response.DifficultyResponseDTO;
import org.com.camerquiz.entities.Difficulty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DifficultyMapper {

    DifficultyResponseDTO toDTO(Difficulty difficulty);

    @Mapping(target = "idDifficulty", ignore = true)

    @Mapping(target = "questions", ignore = true)


    Difficulty toEntity(DifficultyRequestDTO difficultyRequestDTO);


    List<DifficultyResponseDTO> toDTOList(List<Difficulty> difficulties);


    List<Difficulty> toEntityList(List<DifficultyRequestDTO> difficulties);


    default Difficulty fromId(Long id) {


        if (id == null) {

            return null;

        }


        Difficulty difficulty = new Difficulty();

        difficulty.setIdDifficulty(id);

        return difficulty;
    }

    default Long toId(Difficulty difficulty) {
        return difficulty == null ? null : difficulty.getIdDifficulty();
    }
}
