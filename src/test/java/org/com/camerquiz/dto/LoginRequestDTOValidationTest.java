package org.com.camerquiz.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.com.camerquiz.dto.request.LoginRequestDTO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("pseudo vide", new LoginRequestDTO("", "Secret#2026"), "pseudo"),
                Arguments.of("pseudo null", new LoginRequestDTO(null, "Secret#2026"), "pseudo"),
                Arguments.of("mot de passe vide", new LoginRequestDTO("alice237", ""), "password"),
                Arguments.of("mot de passe null", new LoginRequestDTO("alice237", null), "password")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    @DisplayName("Validation LoginRequestDTO : détecte pseudo ou mot de passe manquant")
    void shouldReportViolationOnExpectedField(String cas, LoginRequestDTO dto, String champ) {
        Set<ConstraintViolation<LoginRequestDTO>> violations = validator.validate(dto);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly(champ);
    }

    @Test
    @DisplayName("Validation LoginRequestDTO : aucune violation pour un DTO valide")
    void validRequest_shouldHaveNoViolation() {
        assertThat(validator.validate(new LoginRequestDTO("alice237", "Secret#2026"))).isEmpty();
    }
}
