package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.mappers.UserGainMapper;
import org.com.camerquiz.mappers.UserMapper;
import org.com.camerquiz.mappers.UserPartyMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.UserGainRepository;
import org.com.camerquiz.repositories.UserPartyRepository;
import org.com.camerquiz.repositories.UserRepository;
import org.com.camerquiz.services.Implementation.UserService;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.Generator;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    Generator generator;
    @Mock
    UserMapper userMapper;
    @Mock
    GainRepository gainRepository;
    @Mock
    PartyRepository partyRepository;
    @Mock
    UserGainRepository userGainRepository;
    @Mock
    UserPartyRepository userPartyRepository;
    @Mock
    UserGainMapper userGainMapper;
    @Mock
    UserPartyMapper userPartyMapper;
    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    private UserRequestDTO validRequest(UserRole role) {
        return new UserRequestDTO(
                "alice@estlc.cm",
                "699123456",
                "alice237",
                "Secret#2026",
                "avatar.png",
                role,
                null
        );
    }

    @Test
    @DisplayName("createdUser : encode le mot de passe, rôle PLAYER et statut ACTIVE par défaut")
    void createdUser_shouldEncodePasswordAndApplyDefaults() {
        // Arrange
        User mapped = new User();
        mapped.setPseudo("alice237");
        mapped.setEmailUser("alice@estlc.cm");

        when(userRepository.existsByPseudo("alice237")).thenReturn(false);
        when(userRepository.existsByEmailUser("alice@estlc.cm")).thenReturn(false);
        when(userMapper.toEntity(any(UserRequestDTO.class))).thenReturn(mapped);
        when(passwordEncoder.encode("Secret#2026")).thenReturn("$2a$encoded");
        when(generator.generateUserId(UserRole.PLAYER)).thenReturn("PYR2026123456");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userMapper.toDTO(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return new UserResponseDTO(
                    u.getIdUser(), u.getEmailUser(), u.getPhoneUser(),
                    u.getPseudo(), u.getAvatarUser(), u.getGlobalScore(),
                    u.getInscriptionDateUser(), u.getUserRole(), u.getUserStatus()
            );
        });

        // Act
        UserResponseDTO result = userService.createdUser(validRequest(null));

        // Assert
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertThat(saved.getPassword()).isEqualTo("$2a$encoded");
        assertThat(saved.getUserRole()).isEqualTo(UserRole.PLAYER);
        assertThat(saved.getUserStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(saved.getIdUser()).isEqualTo("PYR2026123456");
        assertThat(saved.getInscriptionDateUser()).isNotNull();
        assertThat(result.userRole()).isEqualTo(UserRole.PLAYER);
    }

    @Test
    @DisplayName("createdUser : lève DuplicatedRessourceException si le pseudo existe déjà")
    void createdUser_shouldThrow_whenPseudoAlreadyExists() {
        // Arrange
        when(userRepository.existsByPseudo("alice237")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.createdUser(validRequest(null)))
                .isInstanceOf(DuplicatedRessourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("createdUser : lève DuplicatedRessourceException si l'e-mail existe déjà")
    void createdUser_shouldThrow_whenEmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByPseudo("alice237")).thenReturn(false);
        when(userRepository.existsByEmailUser("alice@estlc.cm")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.createdUser(validRequest(null)))
                .isInstanceOf(DuplicatedRessourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("createdUser : force le rôle PLAYER même si ADMIN est envoyé (Bug #4)")
    void createdUser_shouldForcePlayerRole_evenIfAdminRequested() {
        // Arrange
        User mapped = new User();
        when(userRepository.existsByPseudo("alice237")).thenReturn(false);
        when(userRepository.existsByEmailUser("alice@estlc.cm")).thenReturn(false);
        when(userMapper.toEntity(any())).thenReturn(mapped);
        when(passwordEncoder.encode(any())).thenReturn("$2a$encoded");
        when(generator.generateUserId(UserRole.PLAYER)).thenReturn("PYR2026123456");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userMapper.toDTO(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return new UserResponseDTO(u.getIdUser(), u.getEmailUser(), u.getPhoneUser(),
                    u.getPseudo(), u.getAvatarUser(), u.getGlobalScore(),
                    u.getInscriptionDateUser(), u.getUserRole(), u.getUserStatus());
        });

        // Act
        UserResponseDTO result = userService.createdUser(validRequest(UserRole.ADMIN));

        // Assert
        assertThat(result.userRole()).isEqualTo(UserRole.PLAYER);
    }

    @Test
    @DisplayName("findUserById : lève RessourceException si l'utilisateur est inconnu (Bug #1)")
    void findUserById_shouldThrow_whenNotFound() {
        when(userRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserById("UNKNOWN"))
                .isInstanceOf(RessourceException.class);
    }

    @Test
    @DisplayName("deleteUserById : suspend l'utilisateur s'il a des gains ou parties (Bug #2)")
    void deleteUserById_shouldSuspend_whenUserHasHistory() {
        User existing = new User();
        existing.setIdUser("PYR2026123456");
        existing.setUserStatus(UserStatus.ACTIVE);

        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(existing));
        when(userGainRepository.existsByIdUser("PYR2026123456")).thenReturn(true);
        when(userPartyRepository.existsByIdUser("PYR2026123456")).thenReturn(false);

        userService.deleteUserById("PYR2026123456");

        assertThat(existing.getUserStatus()).isEqualTo(UserStatus.SUSPEND);
        verify(userRepository).save(existing);
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("updatedUser : conserve inscriptionDateUser, userRole et globalScore (Bug #3)")
    void updatedUser_shouldPreserveInscriptionDateRoleAndScore() {
        Date originalDate = new Date(1_700_000_000_000L);
        User existing = new User();
        existing.setIdUser("PYR2026123456");
        existing.setPseudo("alice237");
        existing.setEmailUser("alice@estlc.cm");
        existing.setInscriptionDateUser(originalDate);
        existing.setUserRole(UserRole.PLAYER);
        existing.setGlobalScore(250);
        existing.setUserStatus(UserStatus.ACTIVE);

        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("Secret#2026")).thenReturn("$2a$newHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userMapper.toDTO(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            return new UserResponseDTO(u.getIdUser(), u.getEmailUser(), u.getPhoneUser(),
                    u.getPseudo(), u.getAvatarUser(), u.getGlobalScore(),
                    u.getInscriptionDateUser(), u.getUserRole(), u.getUserStatus());
        });

        UserResponseDTO result = userService.updatedUser("PYR2026123456", validRequest(UserRole.ADMIN));

        assertThat(result.inscriptionDateUser()).isEqualTo(originalDate);
        assertThat(result.userRole()).isEqualTo(UserRole.PLAYER);
        assertThat(result.globalScore()).isEqualTo(250);
    }
}
