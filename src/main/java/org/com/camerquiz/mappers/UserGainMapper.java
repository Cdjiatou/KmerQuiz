package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.UserGainRequestDTO;
import org.com.camerquiz.dto.response.UserGainResponseDTO;
import org.com.camerquiz.entities.UserGain;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")

public interface UserGainMapper {


    UserGainResponseDTO toDTO(UserGain userGain);


    UserGain toEntity(UserGainRequestDTO userGainRequestDTO);

    List<UserGainResponseDTO> toDTOList(List<UserGain> userGains);

    List<UserGain> toEntityList(List<UserGainRequestDTO> userGains);
}
