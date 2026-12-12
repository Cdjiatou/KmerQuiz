package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.entities.Party;
import org.com.camerquiz.entities.Quiz;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.mappers.QuizMapper;
import org.com.camerquiz.mappers.QuizQuestionMapper;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.QuizRepository;
import org.com.camerquiz.repositories.UserRepository;
import org.com.camerquiz.services.Implementation.QuizService;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.PlayStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    QuizRepository quizRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PartyRepository partyRepository;
    @Mock
    QuizMapper quizMapper;
    @Mock
    QuizQuestionMapper quizQuestionMapper;

    @InjectMocks
    QuizService quizService;

    private QuizRequestDTO request(Date begin, Date end) {
        return new QuizRequestDTO(
                "Culture Cameroun",
                "Histoire et géographie",
                begin,
                end,
                100.0,
                50.0,
                15,
                10,
                "PARTY-1"
        );
    }

    private QuizResponseDTO responseDto(long id) {
        return new QuizResponseDTO(
                id,
                "Culture Cameroun",
                "Histoire et géographie",
                new Date(),
                new Date(),
                100.0,
                50.0,
                15,
                10,
                false,
                PlayStatus.IN_STANDBY,
                "PARTY-1",
                null
        );
    }

    @Test
    @DisplayName("createQuiz : statut IN_STANDBY, non validé, utilisateur et partie associés")
    void createQuiz_shouldApplyDefaults() {
        // Arrange
        Date now = new Date();
        User user = new User();
        user.setIdUser("PYR2026123456");
        Party party = new Party();
        party.setCodeParty("PARTY-1");

        Quiz mapped = new Quiz();
        mapped.setBeginDateQuiz(now);

        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(user));
        when(partyRepository.findById("PARTY-1")).thenReturn(Optional.of(party));
        when(quizMapper.toEntity(any(QuizRequestDTO.class))).thenReturn(mapped);
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));
        when(quizMapper.toDTO(any(Quiz.class))).thenReturn(responseDto(1L));

        // Act
        QuizResponseDTO result = quizService.createQuiz(request(now, now), "PYR2026123456");

        // Assert
        ArgumentCaptor<Quiz> captor = ArgumentCaptor.forClass(Quiz.class);
        verify(quizRepository).save(captor.capture());
        Quiz saved = captor.getValue();
        assertThat(saved.getQuizStatus()).isEqualTo(PlayStatus.IN_STANDBY);
        assertThat(saved.isValidatedQuiz()).isFalse();
        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getParty()).isSameAs(party);
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("createQuiz : lève RessourceException si l'utilisateur n'existe pas")
    void createQuiz_shouldThrow_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> quizService.createQuiz(request(new Date(), new Date()), "UNKNOWN"))
                .isInstanceOf(RessourceException.class)
                .hasMessageContaining("Utilisateur introuvable");
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("createQuiz : lève RessourceException si la partie n'existe pas")
    void createQuiz_shouldThrow_whenPartyDoesNotExist() {
        // Arrange
        User user = new User();
        user.setIdUser("PYR2026123456");
        when(userRepository.findById("PYR2026123456")).thenReturn(Optional.of(user));
        when(partyRepository.findById("PARTY-1")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> quizService.createQuiz(request(new Date(), new Date()), "PYR2026123456"))
                .isInstanceOf(RessourceException.class)
                .hasMessageContaining("Partie introuvable");
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("getQuizById : retourne le DTO mappé si le quiz existe")
    void getQuizById_shouldReturnMappedDto() {
        // Arrange
        Quiz quiz = new Quiz();
        quiz.setIdQuiz(1L);
        QuizResponseDTO expected = responseDto(1L);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizMapper.toDTO(quiz)).thenReturn(expected);

        // Act
        QuizResponseDTO actual = quizService.getQuizById(1L);

        // Assert
        assertThat(actual).isEqualTo(expected);
        verify(quizMapper).toDTO(quiz);
    }

    @Test
    @DisplayName("updateQuiz : met à jour les champs et la partie")
    void updateQuiz_shouldUpdateFieldsAndParty() {
        // Arrange
        Date newBegin = new Date();
        Date newEnd = new Date(newBegin.getTime() + 3600_000);
        Party newParty = new Party();
        newParty.setCodeParty("PARTY-1");

        Quiz existing = new Quiz();
        existing.setIdQuiz(5L);
        existing.setTitleQuiz("Ancien titre");

        when(quizRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(partyRepository.findById("PARTY-1")).thenReturn(Optional.of(newParty));
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));
        when(quizMapper.toDTO(any(Quiz.class))).thenReturn(responseDto(5L));

        // Act
        quizService.updateQuiz(5L, request(newBegin, newEnd));

        // Assert
        assertThat(existing.getTitleQuiz()).isEqualTo("Culture Cameroun");
        assertThat(existing.getBeginDateQuiz()).isEqualTo(newBegin);
        assertThat(existing.getParty()).isSameAs(newParty);
        verify(quizRepository).save(existing);
    }

    @Test
    @DisplayName("deleteQuiz : lève RessourceException si le quiz est absent")
    void deleteQuiz_shouldThrow_whenQuizIsAbsent() {
        // Arrange
        when(quizRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> quizService.deleteQuiz(99L))
                .isInstanceOf(RessourceException.class)
                .hasMessageContaining("99");
        verify(quizRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteQuiz : supprime le quiz s'il existe")
    void deleteQuiz_shouldDelete_whenQuizExists() {
        // Arrange
        when(quizRepository.existsById(1L)).thenReturn(true);

        // Act
        quizService.deleteQuiz(1L);

        // Assert
        verify(quizRepository).deleteById(1L);
    }

    @Test
    @DisplayName("findAll : retourne tous les quiz mappés")
    void findAll_shouldReturnMappedList() {
        // Arrange
        List<Quiz> quizzes = List.of(new Quiz());
        List<QuizResponseDTO> dtos = List.of(responseDto(1L));
        when(quizRepository.findAll()).thenReturn(quizzes);
        when(quizMapper.toDTOList(quizzes)).thenReturn(dtos);

        // Act
        List<QuizResponseDTO> result = quizService.findAll();

        // Assert
        assertThat(result).hasSize(1);
    }

    // ─── Tâche 8.3 : TDD validateQuiz ─────────────────────────────────────────

    @Test
    @DisplayName("validateQuiz : lève RessourceException (404) si quiz inexistant")
    void validateQuiz_shouldThrow404_whenQuizNotFound() {
        when(quizRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizService.validateQuiz(99L))
                .isInstanceOf(RessourceException.class);
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("validateQuiz : lève DuplicatedRessourceException (409) si déjà validé")
    void validateQuiz_shouldThrow409_whenAlreadyValidated() {
        Quiz quiz = new Quiz();
        quiz.setIdQuiz(1L);
        quiz.setValidatedQuiz(true);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        assertThatThrownBy(() -> quizService.validateQuiz(1L))
                .isInstanceOf(DuplicatedRessourceException.class);
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("validateQuiz : lève IllegalArgumentException (400) si quiz FINISH")
    void validateQuiz_shouldThrow400_whenQuizIsFinished() {
        Quiz quiz = new Quiz();
        quiz.setIdQuiz(1L);
        quiz.setValidatedQuiz(false);
        quiz.setQuizStatus(PlayStatus.FINISH);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        assertThatThrownBy(() -> quizService.validateQuiz(1L))
                .isInstanceOf(IllegalArgumentException.class);
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("validateQuiz : lève IllegalArgumentException (400) si minScore > totalScore")
    void validateQuiz_shouldThrow400_whenMinScoreExceedsTotalScore() {
        Quiz quiz = new Quiz();
        quiz.setIdQuiz(1L);
        quiz.setValidatedQuiz(false);
        quiz.setQuizStatus(PlayStatus.IN_STANDBY);
        quiz.setMinScoreSquiz(120);
        quiz.setTotalScoreQuiz(100);
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        assertThatThrownBy(() -> quizService.validateQuiz(1L))
                .isInstanceOf(IllegalArgumentException.class);
        verify(quizRepository, never()).save(any());
    }

    @Test
    @DisplayName("validateQuiz : passe isValidatedQuiz à true et quizStatus à IN_PROGRESS")
    void validateQuiz_shouldSucceed_whenValid() {
        Quiz quiz = new Quiz();
        quiz.setIdQuiz(1L);
        quiz.setValidatedQuiz(false);
        quiz.setQuizStatus(PlayStatus.IN_STANDBY);
        quiz.setMinScoreSquiz(50);
        quiz.setTotalScoreQuiz(100);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizRepository.save(any(Quiz.class))).thenAnswer(inv -> inv.getArgument(0));
        when(quizMapper.toDTO(any(Quiz.class))).thenAnswer(inv -> {
            Quiz q = inv.getArgument(0);
            return new QuizResponseDTO(q.getIdQuiz(), "Q", null, null, null,
                    q.getTotalScoreQuiz(), q.getMinScoreSquiz(), 10, 5,
                    q.isValidatedQuiz(), q.getQuizStatus(), "P1", null);
        });

        QuizResponseDTO result = quizService.validateQuiz(1L);

        assertThat(quiz.isValidatedQuiz()).isTrue();
        assertThat(quiz.getQuizStatus()).isEqualTo(PlayStatus.IN_PROGRESS);
        assertThat(result.isValidatedQuiz()).isTrue();
    }
}
