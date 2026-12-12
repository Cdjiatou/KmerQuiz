package org.com.camerquiz.dto.response;

public record ResponseResponseDTO(

        long idResponse,

        String labelReponse,

        boolean labelresponse,

        boolean isCorrect,

        long idQuestion
) {
}
