package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.entities.Party;
import org.com.camerquiz.entities.UserParty;
import org.com.camerquiz.mappers.PartyMapper;
import org.com.camerquiz.mappers.QuizMapper;
import org.com.camerquiz.mappers.UserMapper;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.UserPartyRepository;
import org.com.camerquiz.services.Implementation.PartyService;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.CodePartyGenerator;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartyServiceTest {

    @Mock
    PartyRepository partyRepository;
    @Mock
    PartyMapper partyMapper;
    @Mock
    QuizMapper quizMapper;
    @Mock
    UserPartyRepository userPartyRepository;
    @Mock
    UserMapper userMapper;
    @Mock
    CodePartyGenerator codePartyGenerator;

    @InjectMocks
    PartyService partyService;

    @Test
    @DisplayName("createParty : génère un codeParty et renseigne createdDate")
    void createParty_shouldGenerateCodeAndDate() {
        // Arrange
        PartyRequestDTO req = new PartyRequestDTO(4, PlayStatus.IN_STANDBY);
        Party mapped = new Party();
        mapped.setMaxPlayers(4);

        when(partyMapper.toEntity(req)).thenReturn(mapped);
        when(codePartyGenerator.generateCodeParty()).thenReturn("CP20261234");
        when(partyRepository.save(any(Party.class))).thenAnswer(inv -> inv.getArgument(0));
        when(partyMapper.toDTO(any(Party.class))).thenAnswer(inv -> {
            Party p = inv.getArgument(0);
            return new PartyResponseDTO(p.getCodeParty(), p.getCreatedDate(), p.getMaxPlayers(), p.getPlayStatus());
        });

        // Act
        PartyResponseDTO result = partyService.createParty(req);

        // Assert
        ArgumentCaptor<Party> captor = ArgumentCaptor.forClass(Party.class);
        verify(partyRepository).save(captor.capture());
        Party saved = captor.getValue();
        assertThat(saved.getCodeParty()).isEqualTo("CP20261234");
        assertThat(saved.getCreatedDate()).isNotNull();
        assertThat(saved.getPlayStatus()).isEqualTo(PlayStatus.IN_STANDBY);
        assertThat(result.codeParty()).isEqualTo("CP20261234");
    }

    @Test
    @DisplayName("deleteParty : lève RessourceException si la partie n'existe pas")
    void deleteParty_shouldThrow_whenPartyNotFound() {
        // Arrange
        when(partyRepository.existsById("UNKNOWN")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> partyService.deleteParty("UNKNOWN"))
                .isInstanceOf(RessourceException.class);
        verify(partyRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteParty : supprime les participants puis la partie")
    void deleteParty_shouldDeleteParticipantsAndParty() {
        // Arrange
        List<UserParty> participants = List.of(new UserParty(), new UserParty());
        when(partyRepository.existsById("CP20261234")).thenReturn(true);
        when(userPartyRepository.findUserPartiesByCodeParty("CP20261234")).thenReturn(participants);

        // Act
        partyService.deleteParty("CP20261234");

        // Assert
        verify(userPartyRepository).deleteAll(participants);
        verify(partyRepository).deleteById("CP20261234");
    }

    @Test
    @DisplayName("deleteParty : supprime la partie directement si aucun participant")
    void deleteParty_shouldDelete_whenNoParticipant() {
        // Arrange
        when(partyRepository.existsById("CP20261234")).thenReturn(true);
        when(userPartyRepository.findUserPartiesByCodeParty("CP20261234")).thenReturn(List.of());

        // Act
        partyService.deleteParty("CP20261234");

        // Assert
        verify(userPartyRepository, never()).deleteAll(any());
        verify(partyRepository).deleteById("CP20261234");
    }

    @Test
    @DisplayName("getQuizzesByParty : retourne une liste vide si quizzes est null")
    void getQuizzesByParty_shouldReturnEmpty_whenQuizzesIsNull() {
        // Arrange
        Party party = new Party();
        party.setCodeParty("CP20261234");
        party.setQuizzes(null);
        when(partyRepository.findById("CP20261234")).thenReturn(Optional.of(party));

        // Act
        List<QuizResponseDTO> result = partyService.getQuizzesByParty("CP20261234");

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(quizMapper);
    }

    @Test
    @DisplayName("updateParty : modifie maxPlayers et playStatus sans changer codeParty")
    void updateParty_shouldChangeMaxPlayersAndStatus() {
        // Arrange
        Party existing = new Party();
        existing.setCodeParty("CP20261234");
        existing.setMaxPlayers(4);
        existing.setPlayStatus(PlayStatus.IN_STANDBY);
        existing.setCreatedDate(new Date());

        PartyRequestDTO updateReq = new PartyRequestDTO(10, PlayStatus.IN_PROGRESS);
        when(partyRepository.findById("CP20261234")).thenReturn(Optional.of(existing));
        when(partyRepository.save(any(Party.class))).thenAnswer(inv -> inv.getArgument(0));
        when(partyMapper.toDTO(any(Party.class))).thenAnswer(inv -> {
            Party p = inv.getArgument(0);
            return new PartyResponseDTO(p.getCodeParty(), p.getCreatedDate(), p.getMaxPlayers(), p.getPlayStatus());
        });

        // Act
        PartyResponseDTO result = partyService.updateParty("CP20261234", updateReq);

        // Assert
        assertThat(existing.getCodeParty()).isEqualTo("CP20261234");
        assertThat(existing.getMaxPlayers()).isEqualTo(10);
        assertThat(existing.getPlayStatus()).isEqualTo(PlayStatus.IN_PROGRESS);
        assertThat(result.maxPlayers()).isEqualTo(10);
        assertThat(result.playStatus()).isEqualTo(PlayStatus.IN_PROGRESS);
    }
}
