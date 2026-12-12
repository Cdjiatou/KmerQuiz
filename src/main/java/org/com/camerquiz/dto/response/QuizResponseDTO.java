package org.com.camerquiz.dto.response;

import org.com.camerquiz.utils.PlayStatus;

import java.util.Date;

public record QuizResponseDTO(

        long idQuiz,

        String titleQuiz,

        String descriptionQuiz,

        Date beginDateQuiz,

        Date endDateQuiz,

        double totalScoreQuiz,

        double minScoreSquiz,

        int durationGame,


        int nberOfQuestionQuiz,

        boolean isValidatedQuiz,

        PlayStatus quizStatus,

        String codeParty,

        UserResponseDTO user
) {
}
