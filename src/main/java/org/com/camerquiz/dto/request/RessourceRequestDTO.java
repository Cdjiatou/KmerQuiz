package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.com.camerquiz.utils.TypeRessource;

public record RessourceRequestDTO(



        @NotBlank
        String nomRessource,

        @NotBlank
        String descriptionRessource,

        @NotBlank
        String urlRessource,

        TypeRessource typeRessource,

        @Positive
        Long IdQuestion,


        String IdGain
) {
}
