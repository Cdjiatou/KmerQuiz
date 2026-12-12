package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.RessourceRequestDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;
import org.com.camerquiz.entities.Ressource;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RessourceMapper {

    @Mapping(target = "idQuestion", source = "question.idQuestion")
    @Mapping(target = "idGain", source = "gain.idGain")
    RessourceResponseDTO toDTO(Ressource ressource);

    @Mapping(target = "idRessource", ignore = true)
    @Mapping(target = "question.idQuestion", source = "IdQuestion")
    @Mapping(target = "gain.idGain", source = "IdGain")
    Ressource toEntity(RessourceRequestDTO ressourceRequestDTO);

    List<RessourceResponseDTO> toDTOList(List<Ressource> ressources);

    List<Ressource> toEntityList(List<RessourceRequestDTO> ressources);
}
