package org.com.camerquiz.controllers;

import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.security.SecurityConfig;
import org.com.camerquiz.security.UserPrincipalService;
import org.com.camerquiz.services.Interfaces.QuizServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.PlayStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuizController.class)
@Import(SecurityConfig.class)
class QuizControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    QuizServiceInt quizService;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    UserPrincipalService userPrincipalService;

    private static final String VALID_BODY = """
            {
              "titleQuiz": "Culture Cameroun",
              "descriptionQuiz": "Histoire et géographie",
              "beginDateQuiz": "01-01-2099 10:00:00",
              "endDateQuiz": "02-01-2099 10:00:00",
              "totalScoreQuiz": 100,
              "minScoreSquiz": 50,
              "durationGame": 15,
              "nberOfQuestionQuiz": 10,
              "codeParty": "PARTY-1"
            }
            """;

    private QuizResponseDTO dto(long id, boolean validated) {
        return new QuizResponseDTO(
                id, "Culture Cameroun", "Histoire et géographie",
                new Date(), new Date(), 100, 50, 15, 10,
                validated, validated ? PlayStatus.IN_PROGRESS : PlayStatus.IN_STANDBY,
                "PARTY-1", null
        );
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/v1/quizzes/{id} : retourne 200 et le JSON du quiz")
    void findById_shouldReturn200AndJson() throws Exception {
        when(quizService.getQuizById(1L)).thenReturn(dto(1L, false));

        mockMvc.perform(get("/api/v1/quizzes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idQuiz").value(1))
                .andExpect(jsonPath("$.titleQuiz").value("Culture Cameroun"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/v1/quizzes/{id} : retourne 404 si absent")
    void findById_shouldReturn404_whenAbsent() throws Exception {
        when(quizService.getQuizById(99L)).thenThrow(new RessourceException("Quiz introuvable avec l'id : 99"));

        mockMvc.perform(get("/api/v1/quizzes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Quiz introuvable avec l'id : 99"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/v1/quizzes : crée un quiz et retourne 201")
    void save_shouldReturn201() throws Exception {
        when(quizService.createQuiz(any(QuizRequestDTO.class), any())).thenReturn(dto(7L, false));

        mockMvc.perform(post("/api/v1/quizzes")
                        .param("idUser", "PYR2026123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idQuiz").value(7));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/v1/quizzes : retourne 400 sans appeler le service si titre vide")
    void save_shouldReturn400_andNotCallService_whenTitleBlank() throws Exception {
        String body = VALID_BODY.replace("Culture Cameroun", "");

        mockMvc.perform(post("/api/v1/quizzes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.titleQuiz").exists());

        verifyNoInteractions(quizService);
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/v1/quizzes/3 : retourne 204 et appelle deleteQuiz(3)")
    void deleteQuiz_shouldReturn204() throws Exception {
        doNothing().when(quizService).deleteQuiz(3L);

        mockMvc.perform(delete("/api/v1/quizzes/3"))
                .andExpect(status().isNoContent());

        verify(quizService).deleteQuiz(3L);
    }

    @Test
    @WithMockUser(authorities = "quiz:validate")
    @DisplayName("PATCH /api/v1/quizzes/1/validate : 200 pour ADMIN avec authority quiz:validate")
    void validateQuiz_shouldReturn200_forAdmin() throws Exception {
        when(quizService.validateQuiz(1L)).thenReturn(dto(1L, true));

        mockMvc.perform(patch("/api/v1/quizzes/1/validate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValidatedQuiz").value(true));
    }

    @Test
    @WithMockUser(authorities = "quiz:read")
    @DisplayName("PATCH /api/v1/quizzes/1/validate : 403 pour PLAYER sans quiz:validate")
    void validateQuiz_shouldReturn403_forPlayer() throws Exception {
        mockMvc.perform(patch("/api/v1/quizzes/1/validate"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(quizService);
    }

    @Test
    @WithMockUser(authorities = "quiz:validate")
    @DisplayName("PATCH /api/v1/quizzes/1/validate : 409 si déjà validé")
    void validateQuiz_shouldReturn409_whenAlreadyValidated() throws Exception {
        when(quizService.validateQuiz(1L)).thenThrow(new DuplicatedRessourceException("Déjà validé"));

        mockMvc.perform(patch("/api/v1/quizzes/1/validate"))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(authorities = "quiz:validate")
    @DisplayName("PATCH /api/v1/quizzes/1/validate : 400 si règle métier invalide")
    void validateQuiz_shouldReturn400_whenBusinessRuleViolated() throws Exception {
        when(quizService.validateQuiz(1L)).thenThrow(new IllegalArgumentException("Quiz terminé"));

        mockMvc.perform(patch("/api/v1/quizzes/1/validate"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/quizzes : refusé sans authentification")
    void anyEndpoint_shouldBeRefused_withoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/quizzes"))
                .andExpect(status().is4xxClientError());
    }
}
