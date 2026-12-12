package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.com.camerquiz.utils.PlayStatus;

public record PartyRequestDTO(


        @Positive
        int maxPlayers,


        @NotNull
        PlayStatus playStatus
) {
}
