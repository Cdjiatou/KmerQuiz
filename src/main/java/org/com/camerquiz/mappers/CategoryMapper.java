package org.com.camerquiz.mappers;

import org.com.camerquiz.dto.request.CategoryRequestDTO;
import org.com.camerquiz.dto.response.CategoryResponseDTO;
import org.com.camerquiz.entities.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponseDTO toDTO(Category category);

    @Mapping(target = "idCategory", ignore = true)
    @Mapping(target = "questions", ignore = true)
    Category toEntity(CategoryRequestDTO categoryRequestDTO);

    List<CategoryResponseDTO> toDTOList(List<Category> categories);

    List<Category> toEntityList(List<CategoryRequestDTO> categories);

    default Category fromId(Long id) {

        if (id == null) {

            return null;
        }
        Category category = new Category();


        category.setIdCategory(id);


        return category;
    }

    default Long toId(Category category)
    {
        return category == null ? null : category.getIdCategory();
    }
}
