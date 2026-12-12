package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.RessourceRequestDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;

import java.util.List;

public interface RessourceServiceInt {

    RessourceResponseDTO createRessource(RessourceRequestDTO ressourceRequestDTO);

    RessourceResponseDTO getRessourceById(long idRessource);

    RessourceResponseDTO updateRessource(long idRessource, RessourceRequestDTO ressourceRequestDTO);

    List<RessourceResponseDTO> findAll();

    void deleteRessource(long idRessource);
}
