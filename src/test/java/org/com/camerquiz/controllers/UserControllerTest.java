package org.com.camerquiz.controllers;

import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.security.SecurityConfig;
import org.com.camerquiz.security.UserPrincipalService;
import org.com.camerquiz.services.Interfaces.UserServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserServiceInt userService;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    UserPrincipalService userPrincipalService;

    private static final String VALID_BODY = """
            {
              "emailUser": "alice@estlc.cm",
              "phoneUser": "699123456",
              "pseudo": "alice237",
              "password": "Secret#2026",
              "avatarUser": "avatar.png"
            }
            """;

    private UserResponseDTO userDto(String id) {
        return new UserResponseDTO(
                id, "alice@estlc.cm", "699123456", "alice237", "avatar.png",
                0, new Date(), UserRole.PLAYER, UserStatus.ACTIVE
        );
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/users : création réussie (201)")
    void createUser_shouldReturn201() throws Exception {
        when(userService.createdUser(any(UserRequestDTO.class))).thenReturn(userDto("PYR2026123456"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUser").value("PYR2026123456"))
                .andExpect(jsonPath("$.pseudo").value("alice237"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/users : doublon retourne 409")
    void createUser_shouldReturn409_whenDuplicate() throws Exception {
        when(userService.createdUser(any(UserRequestDTO.class)))
                .thenThrow(new DuplicatedRessourceException("Pseudo déjà utilisé"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/users : corps invalide retourne 400 sans appeler le service")
    void createUser_shouldReturn400_whenInvalid() throws Exception {
        String invalidBody = """
                {
                  "emailUser": "pas-un-email",
                  "phoneUser": "123",
                  "pseudo": "abc",
                  "password": "123",
                  "avatarUser": ""
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/users/{idUser} : retourne 404 si introuvable")
    void getUserById_shouldReturn404_whenAbsent() throws Exception {
        when(userService.findUserById("UNKNOWN"))
                .thenThrow(new RessourceException("Utilisateur introuvable : UNKNOWN"));

        mockMvc.perform(get("/api/users/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/users : retourne la liste des utilisateurs (200)")
    void getAllUsers_shouldReturn200() throws Exception {
        when(userService.findAllUsers()).thenReturn(List.of(userDto("PYR2026123456")));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pseudo").value("alice237"));
    }

    @Test
    @DisplayName("GET /api/users : refusé sans authentification")
    void getAllUsers_shouldBeRefused_withoutAuth() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().is4xxClientError());
    }
}
