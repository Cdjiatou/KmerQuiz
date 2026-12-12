package org.com.camerquiz.dto.response;

import java.util.List;

public record QuestionResponseDTO(
        long idQuestion,
        String questionText1,
        String questionText2,
        String questionText3,
        int durationQuestion,
        Long idDifficulty,
        List<Long> categoryIds,
        List<Long> responseIds
) {
}
