package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record UserPartyRequestDTO(
        @NotBlank
        String idUser,

        @Positive
        long codeParty,

        @PositiveOrZero
        double scorePlayer
) {
}
