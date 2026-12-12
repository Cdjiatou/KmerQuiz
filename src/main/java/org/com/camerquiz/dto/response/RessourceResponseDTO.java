package org.com.camerquiz.dto.response;

import org.com.camerquiz.utils.TypeRessource;

public record RessourceResponseDTO(

        long idRessource,

        String nomRessource,

        String descriptionRessource,

        String urlRessource,

        TypeRessource typeRessource,

        Long idQuestion,

        String idGain
) {
}
