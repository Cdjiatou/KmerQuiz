package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.User;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    private User user(String id, String pseudo, String email, String avatar) {
        User u = new User();
        u.setIdUser(id);
        u.setPseudo(pseudo);
        u.setEmailUser(email);
        u.setPhoneUser("699123456");
        u.setPassword("hash");
        u.setInscriptionDateUser(new Date());
        u.setUserRole(UserRole.PLAYER);
        u.setUserStatus(UserStatus.ACTIVE);
        u.setAvatarUser(avatar);
        return u;
    }

    @BeforeEach
    void setUp() {
        userRepository.saveAll(List.of(
                user("PYR2026000001", "ngonoAlice", "alice@estlc.cm", "alice.png"),
                user("PYR2026000002", "essombaBob", "bob@gmail.com", "bob.png")
        ));
    }

    @Test
    @DisplayName("existsByPseudo : détecte un pseudo existant")
    void existsByPseudo_shouldDetectExistingPseudo() {
        assertThat(userRepository.existsByPseudo("ngonoAlice")).isTrue();
        assertThat(userRepository.existsByPseudo("inconnu99")).isFalse();
    }

    @Test
    @DisplayName("existsByEmailUser : détecte un email existant")
    void existsByEmailUser_shouldDetectExistingEmail() {
        assertThat(userRepository.existsByEmailUser("alice@estlc.cm")).isTrue();
        assertThat(userRepository.existsByEmailUser("nobody@estlc.cm")).isFalse();
    }

    @Test
    @DisplayName("findUserByPseudo : retourne l'utilisateur correspondant")
    void findUserByPseudo_shouldReturnUser() {
        assertThat(userRepository.findUserByPseudo("ngonoAlice"))
                .isPresent()
                .get()
                .extracting(User::getEmailUser)
                .isEqualTo("alice@estlc.cm");
    }

    @Test
    @DisplayName("findAllByPseudoContainingIgnoreCaseOrEmailUserContainingIgnoreCase : recherche partielle insensible à la casse")
    void searchByPseudoOrEmail_shouldMatchPartialIgnoreCase() {
        assertThat(userRepository.findAllByPseudoContainingIgnoreCaseOrEmailUserContainingIgnoreCase("estlc", "estlc"))
                .extracting(User::getPseudo)
                .containsExactly("ngonoAlice");

        assertThat(userRepository.findAllByPseudoContainingIgnoreCaseOrEmailUserContainingIgnoreCase("BOB", "BOB"))
                .extracting(User::getPseudo)
                .containsExactly("essombaBob");

        assertThat(userRepository.findAllByPseudoContainingIgnoreCaseOrEmailUserContainingIgnoreCase("ngono", "ngono"))
                .extracting(User::getPseudo)
                .containsExactly("ngonoAlice");
    }
}
