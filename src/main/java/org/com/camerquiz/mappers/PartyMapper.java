package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.entities.Party;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PartyMapper {

    PartyResponseDTO toDTO(Party party);


    @Mapping(target = "createdDate", expression = "java(new java.util.Date())")

    @Mapping(target = "codeParty", ignore = true)

    @Mapping(target = "quizzes", ignore = true)

    Party toEntity(PartyRequestDTO partyRequestDTO);

    List<PartyResponseDTO> toDTOList(List<Party> parties);

    List<Party> toEntityList(List<PartyRequestDTO> parties);
}
