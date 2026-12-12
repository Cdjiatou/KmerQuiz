package org.com.camerquiz.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class UserRequestDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("pseudo de 7 caractères", new UserRequestDTO("alice@estlc.cm", "699123456", "alice23", "Secret#26", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "pseudo"),
                Arguments.of("pseudo de 11 caractères", new UserRequestDTO("alice@estlc.cm", "699123456", "alice237890", "Secret#26", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "pseudo"),
                Arguments.of("e-mail mal formé", new UserRequestDTO("pas-un-email", "699123456", "alice237", "Secret#26", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "emailUser"),
                Arguments.of("téléphone de 8 chiffres", new UserRequestDTO("alice@estlc.cm", "69912345", "alice237", "Secret#26", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "phoneUser"),
                Arguments.of("mot de passe de 7 caractères", new UserRequestDTO("alice@estlc.cm", "699123456", "alice237", "Secret7", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "password"),
                Arguments.of("mot de passe null", new UserRequestDTO("alice@estlc.cm", "699123456", "alice237", null, "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "password"),
                Arguments.of("e-mail null", new UserRequestDTO(null, "699123456", "alice237", "Secret#26", "avatar.png", UserRole.PLAYER, UserStatus.ACTIVE), "emailUser")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRequests")
    @DisplayName("Validation UserRequestDTO : détecte chaque champ invalide")
    void shouldReportViolationOnExpectedField(String cas, UserRequestDTO dto, String champ) {
        Set<ConstraintViolation<UserRequestDTO>> violations = validator.validate(dto);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly(champ);
    }

    @Test
    @DisplayName("Validation UserRequestDTO : aucune violation pour un DTO valide")
    void validRequest_shouldHaveNoViolation() {
        var dto = new UserRequestDTO(
                "alice@estlc.cm", "699123456", "alice237", "Secret#2026", "avatar.png",
                UserRole.PLAYER, UserStatus.ACTIVE
        );
        assertThat(validator.validate(dto)).isEmpty();
    }
}
