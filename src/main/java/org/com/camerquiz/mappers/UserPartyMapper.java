package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.UserPartyRequestDTO;
import org.com.camerquiz.dto.response.UserPartyResponseDTO;
import org.com.camerquiz.entities.UserParty;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")

public interface UserPartyMapper {

    UserPartyResponseDTO toDTO(UserParty userParty);



    UserParty toEntity(UserPartyRequestDTO userPartyRequestDTO);



    List<UserPartyResponseDTO> toDTOList(List<UserParty> userParties);



    List<UserParty> toEntityList(List<UserPartyRequestDTO> userParties);
}
