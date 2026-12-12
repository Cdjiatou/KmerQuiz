package org.com.camerquiz.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Date;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class QuizRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    static Stream<Arguments> invalidRequests() {
        Date futur = new Date(System.currentTimeMillis() + 3_600_000L);
        Date hier = new Date(System.currentTimeMillis() - 86_400_000L);

        return Stream.of(
                Arguments.of("titre vide", new QuizRequestDTO("", null, futur, futur, 100, 0, 15, 10, "P1"), "titleQuiz"),
                Arguments.of("score total nul", new QuizRequestDTO("Quiz valide", null, futur, futur, 0, 0, 15, 10, "P1"), "totalScoreQuiz"),
                Arguments.of("aucune question", new QuizRequestDTO("Quiz valide", null, futur, futur, 100, 0, 15, 0, "P1"), "nberOfQuestionQuiz"),
                Arguments.of("durée nulle", new QuizRequestDTO("Quiz valide", null, futur, futur, 100, 0, 0, 10, "P1"), "durationGame"),
                Arguments.of("date de début passée", new QuizRequestDTO("Quiz valide", null, hier, futur, 100, 0, 15, 10, "P1"), "beginDateQuiz"),
                Arguments.of("date de fin absente", new QuizRequestDTO("Quiz valide", null, futur, null, 100, 0, 15, 10, "P1"), "endDateQuiz"),
                Arguments.of("partie absente", new QuizRequestDTO("Quiz valide", null, futur, futur, 100, 0, 15, 10, null), "codeParty")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    @DisplayName("Validation QuizRequestDTO : détecte chaque champ invalide")
    void shouldReportViolationOnExpectedField(String cas, QuizRequestDTO dto, String champ) {
        // Act
        Set<ConstraintViolation<QuizRequestDTO>> violations = validator.validate(dto);

        // Assert
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly(champ);
    }

    @Test
    @DisplayName("Validation QuizRequestDTO : aucune violation pour un DTO valide")
    void validRequest_shouldHaveNoViolation() {
        // Arrange
        Date futur = new Date(System.currentTimeMillis() + 3_600_000L);
        var dto = new QuizRequestDTO("Quiz valide", "Description", futur, futur, 100, 0, 15, 10, "P1");

        // Act & Assert
        assertThat(validator.validate(dto)).isEmpty();
    }
}
