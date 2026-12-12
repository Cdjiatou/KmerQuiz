package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.QuestionRequestDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.entities.Category;
import org.com.camerquiz.entities.Difficulty;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.mappers.ResponseMapper;
import org.com.camerquiz.mappers.RessourceMapper;
import org.com.camerquiz.repositories.CategoryRepository;
import org.com.camerquiz.repositories.DifficultyRepository;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.services.Implementation.QuestionService;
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
class QuestionServiceTest {

    @Mock
    QuestionParty questionRepository;
    @Mock
    QuestionMapper questionMapper;
    @Mock
    ResponseMapper responseMapper;
    @Mock
    RessourceMapper ressourceMapper;
    @Mock
    DifficultyRepository difficultyRepository;
    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    QuestionService questionService;

    @Test
    @DisplayName("createQuestion : rattache difficulté et catégories et sauvegarde")
    void createQuestion_shouldSaveWithDifficultyAndCategories() {
        QuestionRequestDTO req = new QuestionRequestDTO("Capitale ?", "Indice", null, 30, 1L, List.of(2L));
        Question q = new Question();
        Difficulty d = new Difficulty();
        Category c = new Category();
        QuestionResponseDTO dto = new QuestionResponseDTO(1L, "Capitale ?", "Indice", null, 30, 1L, List.of(2L), List.of());

        when(questionMapper.toEntity(req)).thenReturn(q);
        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(d));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(c));
        when(questionRepository.save(q)).thenReturn(q);
        when(questionMapper.toDTO(q)).thenReturn(dto);

        assertThat(questionService.createQuestion(req)).isEqualTo(dto);
    }

    @Test
    @DisplayName("getQuestionById, updateQuestion, findAll, getResponses, getRessources, deleteQuestion")
    void crudAndRelations_shouldWork() {
        Question q = new Question();
        q.setIdQuestion(1L);
        q.setQuestionText1("Q1");
        q.setResponses(List.of());
        q.setRessources(List.of());
        Difficulty d = new Difficulty();
        Category c = new Category();
        QuestionRequestDTO req = new QuestionRequestDTO("Q1 maj", null, null, 20, 1L, List.of(2L));
        QuestionResponseDTO dto = new QuestionResponseDTO(1L, "Q1 maj", null, null, 20, 1L, List.of(2L), List.of());

        when(questionRepository.findById(1L)).thenReturn(Optional.of(q));
        when(questionMapper.toDTO(q)).thenReturn(dto);
        assertThat(questionService.getQuestionById(1L)).isEqualTo(dto);

        when(difficultyRepository.findById(1L)).thenReturn(Optional.of(d));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(c));
        when(questionRepository.save(q)).thenReturn(q);
        assertThat(questionService.updateQuestion(1L, req)).isEqualTo(dto);

        when(questionRepository.findAll()).thenReturn(List.of(q));
        when(questionMapper.toDTOList(List.of(q))).thenReturn(List.of(dto));
        assertThat(questionService.findAll()).containsExactly(dto);

        when(responseMapper.toDTOList(List.of())).thenReturn(List.of());
        assertThat(questionService.getResponses(1L)).isEmpty();

        when(ressourceMapper.toDTOList(List.of())).thenReturn(List.of());
        assertThat(questionService.getRessources(1L)).isEmpty();

        when(questionRepository.existsById(1L)).thenReturn(true);
        questionService.deleteQuestion(1L);
        verify(questionRepository).deleteById(1L);

        when(questionRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> questionService.deleteQuestion(99L)).isInstanceOf(RessourceException.class);
    }
}
