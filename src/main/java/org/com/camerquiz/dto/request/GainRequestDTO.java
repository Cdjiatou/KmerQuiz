package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.com.camerquiz.utils.TypeGain;

public record GainRequestDTO(

        @NotBlank
        String idGain,

        @NotBlank
        String nomGain,

        @NotNull
        TypeGain typeGain,

        @PositiveOrZero
        double scoreMin
) {
}
