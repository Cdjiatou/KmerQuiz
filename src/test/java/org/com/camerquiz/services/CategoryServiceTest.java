package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.CategoryRequestDTO;
import org.com.camerquiz.dto.response.CategoryResponseDTO;
import org.com.camerquiz.entities.Category;
import org.com.camerquiz.mappers.CategoryMapper;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.repositories.CategoryRepository;
import org.com.camerquiz.services.Implementation.CategoryService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    CategoryRepository categoryRepository;
    @Mock
    CategoryMapper categoryMapper;
    @Mock
    QuestionMapper questionMapper;

    @InjectMocks
    CategoryService categoryService;

    @Test
    @DisplayName("save : enregistre une nouvelle catégorie")
    void save_shouldSaveCategory() {
        CategoryRequestDTO req = new CategoryRequestDTO("Histoire", "Histoire du Cameroun");
        Category entity = new Category();
        entity.setLabelCategory("Histoire");
        CategoryResponseDTO expected = new CategoryResponseDTO(1L, "Histoire", "Histoire du Cameroun");

        when(categoryRepository.findAll()).thenReturn(List.of());
        when(categoryMapper.toEntity(req)).thenReturn(entity);
        when(categoryRepository.save(entity)).thenReturn(entity);
        when(categoryMapper.toDTO(entity)).thenReturn(expected);

        assertThat(categoryService.save(req)).isEqualTo(expected);
    }

    @Test
    @DisplayName("save : lève DuplicatedRessourceException si label déjà existant")
    void save_shouldThrow_whenDuplicateLabel() {
        Category existing = new Category();
        existing.setLabelCategory("Histoire");
        when(categoryRepository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> categoryService.save(new CategoryRequestDTO("histoire", "desc")))
                .isInstanceOf(DuplicatedRessourceException.class);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("update : met à jour une catégorie existante")
    void update_shouldUpdateCategory() {
        Category existing = new Category();
        existing.setIdCategory(1L);
        existing.setLabelCategory("Ancien");
        CategoryResponseDTO expected = new CategoryResponseDTO(1L, "Nouveau", "desc");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findAll()).thenReturn(List.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);
        when(categoryMapper.toDTO(existing)).thenReturn(expected);

        assertThat(categoryService.update(1L, new CategoryRequestDTO("Nouveau", "desc"))).isEqualTo(expected);
    }

    @Test
    @DisplayName("getCategoryById : lève RessourceException si absente")
    void getCategoryById_shouldThrow_whenNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(RessourceException.class);
    }

    @Test
    @DisplayName("findBYCategoryName : filtre par nom insensible à la casse")
    void findByCategoryName_shouldFilter() {
        Category c1 = new Category();
        c1.setLabelCategory("Sciences");
        Category c2 = new Category();
        c2.setLabelCategory("Histoire");
        CategoryResponseDTO dto1 = new CategoryResponseDTO(1L, "Sciences", null);

        when(categoryRepository.findAll()).thenReturn(List.of(c1, c2));
        when(categoryMapper.toDTO(c1)).thenReturn(dto1);

        assertThat(categoryService.findBYCategoryName("sci")).containsExactly(dto1);
    }

    @Test
    @DisplayName("delete : supprime si présente, lève RessourceException sinon")
    void delete_shouldDeleteOrThrow() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        categoryService.delete(1L);
        verify(categoryRepository).deleteById(1L);

        when(categoryRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> categoryService.delete(99L)).isInstanceOf(RessourceException.class);
    }

    @Test
    @DisplayName("findAllQuestion : retourne les questions mappées")
    void findAllQuestion_shouldReturnQuestions() {
        Category c = new Category();
        c.setQuestions(List.of());
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(c));
        when(questionMapper.toDTOList(List.of())).thenReturn(List.of());

        assertThat(categoryService.findAllQuestion(1L)).isEmpty();
    }
}
