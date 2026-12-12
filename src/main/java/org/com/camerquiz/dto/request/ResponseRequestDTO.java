package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ResponseRequestDTO(


       @NotBlank
       String labelReponse,


       @Positive
        long questionId
) {
}
