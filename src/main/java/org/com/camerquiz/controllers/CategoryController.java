package org.com.camerquiz.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.CategoryRequestDTO;
import org.com.camerquiz.dto.response.CategoryResponseDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.services.Interfaces.CategoryServiceInt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryServiceInt categoryService;



    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(


            @Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {


        return ResponseEntity.status(HttpStatus.CREATED)


                .body(categoryService.save(categoryRequestDTO));
    }




    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> updateCategory(

            @PathVariable long id,

            @Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {


        return ResponseEntity.ok(categoryService.update(id, categoryRequestDTO));
    }



    @GetMapping("/search")
    public ResponseEntity<List<CategoryResponseDTO>> searchByName(


            @RequestParam String name) {


        return ResponseEntity.ok(categoryService.findBYCategoryName(name));
    }



    @GetMapping("/{idCategory}")
    public ResponseEntity<CategoryResponseDTO> getCategoryById(


            @PathVariable long idCategory) {


        return ResponseEntity.ok(categoryService.getCategoryById(idCategory));
    }




    @DeleteMapping("/{idCategory}")
    public ResponseEntity<Void> deleteCategory(@PathVariable long idCategory) {


        categoryService.delete(idCategory);


        return ResponseEntity.noContent().build();
    }




    @GetMapping("/{idCategory}/questions")
    public ResponseEntity<List<QuestionResponseDTO>>
             getQuestions(


            @PathVariable long idCategory
        ) {



        return ResponseEntity.ok
                (categoryService.
                        findAllQuestion(idCategory)
                );
    }
}
