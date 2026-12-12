package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.CategoryRequestDTO;
import org.com.camerquiz.dto.response.CategoryResponseDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;

import java.util.List;

public interface CategoryServiceInt {

    CategoryResponseDTO save(CategoryRequestDTO categoryRequestDTO);

    CategoryResponseDTO update(long id, CategoryRequestDTO categoryRequestDTO);

    List<CategoryResponseDTO> findBYCategoryName(String categoryName);

    CategoryResponseDTO getCategoryById(long idCategory);

    void delete(long idCategory);

    List<QuestionResponseDTO> findAllQuestion(long idCategory);
}
