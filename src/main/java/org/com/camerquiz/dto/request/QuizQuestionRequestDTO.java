package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record QuizQuestionRequestDTO(

        @Positive
        long idQuiz,

        @Positive
        long idQuestion,

        @NotNull
        Boolean status
) {
}
