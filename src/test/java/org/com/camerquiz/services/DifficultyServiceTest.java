package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.DifficultyRequestDTO;
import org.com.camerquiz.entities.Difficulty;
import org.com.camerquiz.mappers.DifficultyMapper;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.repositories.DifficultyRepository;
import org.com.camerquiz.services.Implementation.DifficultyService;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DifficultyServiceTest {

    @Mock
    DifficultyRepository difficultyRepository;
    @Mock
    DifficultyMapper difficultyMapper;
    @Mock
    QuestionMapper questionMapper;

    @InjectMocks
    DifficultyService difficultyService;

    @Test
    @DisplayName("save : enregistre une difficulté ou lève DuplicatedRessourceException")
    void save_shouldSaveOrThrow() {
        DifficultyRequestDTO req = new DifficultyRequestDTO("Facile");
        Difficulty entity = new Difficulty();
        entity.setLabelDifficulty("Facile");

        when(difficultyRepository.existsByLabelDifficultyIgnoreCase("Facile")).thenReturn(false);
        when(difficultyMapper.toEntity(req)).thenReturn(entity);
        when(difficultyRepository.save(entity)).thenReturn(entity);

        assertThat(difficultyService.save(req).labelDifficulty()).isEqualTo("Facile");

        when(difficultyRepository.existsByLabelDifficultyIgnoreCase("Facile")).thenReturn(true);
        assertThatThrownBy(() -> difficultyService.save(req)).isInstanceOf(DuplicatedRessourceException.class);
    }

    @Test
    @DisplayName("getDifficultyById & update : retourne ou met à jour")
    void getAndUpdate_shouldWork() {
        Difficulty d = new Difficulty();
        d.setLabelDifficulty("Moyen");
        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(d));
        assertThat(difficultyService.getDifficultyById(1L).labelDifficulty()).isEqualTo("Moyen");

        when(difficultyRepository.findByLabelDifficultyIgnoreCase("Moyen")).thenReturn(Optional.of(d));
        when(difficultyRepository.save(d)).thenReturn(d);
        assertThat(difficultyService.update(new DifficultyRequestDTO("Moyen")).labelDifficulty()).isEqualTo("Moyen");
    }

    @Test
    @DisplayName("getByLabelDifficulty, delete et findAllQuestion")
    void searchDeleteAndQuestions_shouldWork() {
        Difficulty d = new Difficulty();
        d.setLabelDifficulty("Difficile");
        d.setQuestions(List.of());

        when(difficultyRepository.findAllByLabelDifficultyContainingIgnoreCase("diff")).thenReturn(List.of(d));
        assertThat(difficultyService.getByLabelDifficulty("diff")).hasSize(1);

        when(difficultyRepository.findByLabelDifficultyIgnoreCase("Difficile")).thenReturn(Optional.of(d));
        difficultyService.deleteByLabelDifficulty("Difficile");
        verify(difficultyRepository).delete(d);

        when(difficultyRepository.existsById(1L)).thenReturn(true);
        difficultyService.deleteDifficulty(1L);
        verify(difficultyRepository).deleteById(1L);

        when(difficultyRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> difficultyService.deleteDifficulty(99L)).isInstanceOf(RessourceException.class);

        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(d));
        when(questionMapper.toDTOList(List.of())).thenReturn(List.of());
        assertThat(difficultyService.findAllQuestion(1L)).isEmpty();
    }
}
