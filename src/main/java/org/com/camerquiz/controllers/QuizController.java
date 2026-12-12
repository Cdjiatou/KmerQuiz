package org.com.camerquiz.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.com.camerquiz.dto.response.QuizQuestionResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.security.UserPrincipal;
import org.com.camerquiz.services.Interfaces.QuizServiceInt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/quizzes", "/api/v1/quizzes"})
@RequiredArgsConstructor
public class QuizController {

    private final QuizServiceInt quizService;

    @PostMapping
    public ResponseEntity<QuizResponseDTO> createQuiz(
            @Valid @RequestBody QuizRequestDTO quizRequestDTO,
            @RequestParam(required = false) String idUser,
            @AuthenticationPrincipal UserPrincipal principal) {
        String resolvedUserId = (principal != null) ? principal.getIdUser() : idUser;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.createQuiz(quizRequestDTO, resolvedUserId));
    }

    @GetMapping
    public ResponseEntity<List<QuizResponseDTO>> findAll() {
        return ResponseEntity.ok(quizService.findAll());
    }

    @GetMapping("/{idQuiz}")
    public ResponseEntity<QuizResponseDTO> getQuizById(@PathVariable long idQuiz) {
        return ResponseEntity.ok(quizService.getQuizById(idQuiz));
    }

    @PutMapping("/{idQuiz}")
    public ResponseEntity<QuizResponseDTO> updateQuiz(
            @PathVariable long idQuiz,
            @Valid @RequestBody QuizRequestDTO quizRequestDTO) {
        return ResponseEntity.ok(quizService.updateQuiz(idQuiz, quizRequestDTO));
    }

    @DeleteMapping("/{idQuiz}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable long idQuiz) {
        quizService.deleteQuiz(idQuiz);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{idQuiz}/validate")
    @PreAuthorize("hasAuthority('quiz:validate')")
    public ResponseEntity<QuizResponseDTO> validateQuiz(@PathVariable long idQuiz) {
        return ResponseEntity.ok(quizService.validateQuiz(idQuiz));
    }

    @GetMapping("/{idQuiz}/questions")
    public ResponseEntity<List<QuizQuestionResponseDTO>> getQuestions(@PathVariable long idQuiz) {
        return ResponseEntity.ok(quizService.getQuestions(idQuiz));
    }
}
