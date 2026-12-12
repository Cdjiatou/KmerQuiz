package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.Date;

public record QuizRequestDTO(

        @NotBlank
        String titleQuiz,

        String descriptionQuiz,

        @NotNull
        @FutureOrPresent
        Date beginDateQuiz,

        @NotNull
        @FutureOrPresent
        Date endDateQuiz,

        @Positive
        double totalScoreQuiz,

        @PositiveOrZero
        double minScoreSquiz,

        @Positive
        int durationGame,

        @Positive
        int nberOfQuestionQuiz,

        @NotNull
        String codeParty
) {
}
