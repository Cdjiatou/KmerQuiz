package org.com.camerquiz.utils;

import org.com.camerquiz.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeneratorTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    Generator generator;

    @Test
    @DisplayName("generateUserId : PLAYER respecte PYR + année + 6 chiffres")
    void generateUserId_shouldMatchPlayerPattern_withCurrentYear() {
        // Arrange
        when(userRepository.existsById(anyString())).thenReturn(false);
        String year = String.valueOf(LocalDate.now().getYear());

        // Act
        String id = generator.generateUserId(UserRole.PLAYER);

        // Assert
        assertThat(id).matches("^PYR\\d{4}\\d{6}$");
        assertThat(id).startsWith("PYR" + year);
    }

    @Test
    @DisplayName("generateUserId : ADMIN commence par ADM + année + 6 chiffres")
    void generateUserId_shouldStartWithAdm_forAdmin() {
        // Arrange
        when(userRepository.existsById(anyString())).thenReturn(false);
        String year = String.valueOf(LocalDate.now().getYear());

        // Act
        String id = generator.generateUserId(UserRole.ADMIN);

        // Assert
        assertThat(id).matches("^ADM\\d{4}\\d{6}$");
        assertThat(id).startsWith("ADM" + year);
    }

    @Test
    @DisplayName("generateUserId : régénère un nouvel identifiant en cas de collision")
    void generateUserId_shouldRetry_onCollision() {
        // Arrange
        when(userRepository.existsById(anyString())).thenReturn(true, false);

        // Act
        String id = generator.generateUserId(UserRole.PLAYER);

        // Assert
        assertThat(id).isNotNull();
        verify(userRepository, times(2)).existsById(anyString());
    }
}
