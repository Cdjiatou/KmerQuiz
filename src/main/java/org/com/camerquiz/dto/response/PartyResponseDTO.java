package org.com.camerquiz.dto.response;

import org.com.camerquiz.utils.PlayStatus;

import java.util.Date;

public record PartyResponseDTO(

        String codeParty,

        Date createdDate,

        int maxPlayers,

        PlayStatus playStatus
) {
}
