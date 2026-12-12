package org.com.camerquiz.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET = "dGVzdC1zZWNyZXQta21lcnF1aXotZXN0bGMtMjAyNi1vaw==";
    private static final String OTHER_SECRET = "YXV0cmUtc2VjcmV0LXBvdXItdGVzdGVyLXNpZ25hdHVyZSEh";

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    @DisplayName("generateToken : génère un jeton valide contenant le nom d'utilisateur")
    void generatedToken_shouldBeValid_andContainUsername() {
        // Act
        String token = jwtService.generateToken("joueur237");

        // Assert
        assertThat(jwtService.validateToken(token)).isTrue();
        assertThat(jwtService.getUsernameFromToken(token)).isEqualTo("joueur237");
    }

    @Test
    @DisplayName("validateToken : rejette un jeton expiré")
    void expiredToken_shouldBeRejected() {
        // Arrange
        JwtService expired = new JwtService(SECRET, -1_000);

        // Act
        String token = expired.generateToken("joueur237");

        // Assert
        assertThat(jwtService.validateToken(token)).isFalse();
    }

    @Test
    @DisplayName("validateToken : rejette un jeton signé avec une autre clé secrète")
    void tokenSignedWithOtherSecret_shouldBeRejected() {
        // Arrange
        JwtService otherService = new JwtService(OTHER_SECRET, 60_000);
        String token = otherService.generateToken("joueur237");

        // Act & Assert
        assertThat(jwtService.validateToken(token)).isFalse();
    }


    @Test
    @DisplayName("validateToken : rejette un jeton modifié d'un caractère")
    void tamperedToken_shouldBeRejected() {
        // Arrange
        String token = jwtService.generateToken("joueur237");
        char last = token.charAt(token.length() - 1);
        char replacement = (last == 'a') ? 'b' : 'a';
        String tampered = token.substring(0, token.length() - 1) + replacement;

        // Act & Assert
        assertThat(jwtService.validateToken(tampered)).isFalse();
    }



    @Test
    @DisplayName("validateToken : rejette une chaîne malformée ('abc')")
    void malformedToken_shouldBeRejected() {
        assertThat(jwtService.validateToken("abc")).isFalse();
    }

    @Test
    @DisplayName("validateToken : rejette une chaîne vide")
    void emptyToken_shouldBeRejected() {
        assertThat(jwtService.validateToken("")).isFalse();
    }
}
