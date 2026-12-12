package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.GainRequestDTO;
import org.com.camerquiz.dto.response.GainResponseDTO;
import org.com.camerquiz.entities.Gain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface GainMapper {

    GainResponseDTO toDTO(Gain gain);

    @Mapping(target = "users", ignore = true)
    @Mapping(target = "ressources", ignore = true)
    Gain toEntity(GainRequestDTO gainRequestDTO);

    List<GainResponseDTO> toDTOList(List<Gain> gains);

    List<Gain> toEntityList(List<GainRequestDTO> gains);
}
