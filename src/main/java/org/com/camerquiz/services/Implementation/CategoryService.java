package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.CategoryRequestDTO;
import org.com.camerquiz.dto.response.CategoryResponseDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.entities.Category;
import org.com.camerquiz.mappers.CategoryMapper;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.repositories.CategoryRepository;
import org.com.camerquiz.services.Interfaces.CategoryServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryServiceInt {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final QuestionMapper questionMapper;

    // ─── Save ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CategoryResponseDTO save(CategoryRequestDTO categoryRequestDTO) {

        // Vérification de doublon sur le label (insensible à la casse)
        boolean exists = categoryRepository.findAll()
                .stream()
                .anyMatch(c -> c.getLabelCategory()
                        .equalsIgnoreCase(categoryRequestDTO.labelCategory()));

        if (exists) {
            throw new DuplicatedRessourceException(
                    "Une catégorie avec le label « " + categoryRequestDTO.labelCategory() + " » existe déjà.");
        }

        Category category = categoryMapper.toEntity(categoryRequestDTO);
        Category saved   = categoryRepository.save(category);
        return categoryMapper.toDTO(saved);
    }

    // ─── Update ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CategoryResponseDTO update(long idCategory, CategoryRequestDTO categoryRequestDTO) {

        Category existing = categoryRepository.findById(idCategory)
                .orElseThrow(() -> new RessourceException(
                        "Catégorie introuvable avec l'id : " + idCategory));

        // Doublon sur le label (en excluant la catégorie elle-même)
        boolean labelTaken = categoryRepository.findAll()
                .stream()
                .anyMatch(c -> c.getIdCategory() != idCategory
                        && c.getLabelCategory().equalsIgnoreCase(categoryRequestDTO.labelCategory()));

        if (labelTaken) {
            throw new DuplicatedRessourceException(
                    "Une autre catégorie porte déjà le label « " + categoryRequestDTO.labelCategory() + " ».");
        }

        existing.setLabelCategory(categoryRequestDTO.labelCategory());
        existing.setDescription(categoryRequestDTO.description());

        Category updated = categoryRepository.save(existing);
        return categoryMapper.toDTO(updated);
    }

    // ─── findByCategoryName ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findBYCategoryName(String categoryName) {

        return categoryRepository.findAll()
                .stream()
                .filter(c -> c.getLabelCategory()
                        .toLowerCase()
                        .contains(categoryName.toLowerCase()))
                .map(categoryMapper::toDTO)
                .toList();
    }

    // ─── getCategoryById ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(long idCategory) {

        Category category = categoryRepository.findById(idCategory)
                .orElseThrow(() -> new RessourceException(
                        "Catégorie introuvable avec l'id : " + idCategory));

        return categoryMapper.toDTO(category);
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void delete(long idCategory) {

        if (!categoryRepository.existsById(idCategory)) {
            throw new RessourceException(
                    "Catégorie introuvable avec l'id : " + idCategory);
        }

        categoryRepository.deleteById(idCategory);
    }

    // ─── findAllQuestion ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> findAllQuestion(long idCategory) {

        Category category = categoryRepository.findById(idCategory)
                .orElseThrow(() -> new RessourceException(
                        "Catégorie introuvable avec l'id : " + idCategory));

        return questionMapper.toDTOList(category.getQuestions());
    }
}
