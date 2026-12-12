package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record UserGainRequestDTO(
        @NotBlank
        String idUser,

        @NotBlank
        String idGain,

        @PositiveOrZero
        double scoreMin
) {
}
