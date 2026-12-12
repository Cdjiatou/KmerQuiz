package org.com.camerquiz.dto.response;

import org.com.camerquiz.utils.TypeGain;

public record GainResponseDTO(


        String idGain,


        String nomGain,


        TypeGain typeGain,


        double scoreMin
) {
}
