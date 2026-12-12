package org.com.camerquiz.dto.response;

public record QuizQuestionResponseDTO(

        long idQuiz,

        long idQuestion,

        Boolean status
) {
}
