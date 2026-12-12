package org.com.camerquiz.controllers;

import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.security.SecurityConfig;
import org.com.camerquiz.security.UserPrincipalService;
import org.com.camerquiz.services.Interfaces.PartyServiceInt;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PartyController.class)
@Import(SecurityConfig.class)
class PartyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    PartyServiceInt partyService;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    UserPrincipalService userPrincipalService;

    private static final String VALID_BODY = """
            {"maxPlayers": 4, "playStatus": "IN_STANDBY"}
            """;

    private PartyResponseDTO dto(String code) {
        return new PartyResponseDTO(code, new Date(), 4, PlayStatus.IN_STANDBY);
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/parties : crée une partie et retourne 201")
    void createParty_shouldReturn201() throws Exception {
        when(partyService.createParty(any(PartyRequestDTO.class))).thenReturn(dto("CP20261234"));

        mockMvc.perform(post("/api/parties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codeParty").value("CP20261234"))
                .andExpect(jsonPath("$.maxPlayers").value(4));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/parties : retourne 400 si maxPlayers <= 0")
    void createParty_shouldReturn400_whenInvalid() throws Exception {
        mockMvc.perform(post("/api/parties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxPlayers\": 0, \"playStatus\": \"IN_STANDBY\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.maxPlayers").exists());

        verifyNoInteractions(partyService);
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/parties/{codeParty} : retourne 200 si trouvée")
    void getPartyById_shouldReturn200() throws Exception {
        when(partyService.getPartyById("CP20261234")).thenReturn(dto("CP20261234"));

        mockMvc.perform(get("/api/parties/CP20261234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codeParty").value("CP20261234"));
    }

    @Test
    @WithMockUser
    @DisplayName("GET /api/parties/{codeParty} : retourne 404 si absente")
    void getPartyById_shouldReturn404_whenAbsent() throws Exception {
        when(partyService.getPartyById("UNKNOWN"))
                .thenThrow(new RessourceException("Partie introuvable"));

        mockMvc.perform(get("/api/parties/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Partie introuvable"));
    }

    @Test
    @WithMockUser
    @DisplayName("PUT /api/parties/{codeParty} : met à jour la partie (200)")
    void updateParty_shouldReturn200() throws Exception {
        when(partyService.updateParty(eq("CP20261234"), any(PartyRequestDTO.class)))
                .thenReturn(new PartyResponseDTO("CP20261234", new Date(), 8, PlayStatus.IN_PROGRESS));

        mockMvc.perform(put("/api/parties/CP20261234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxPlayers\": 8, \"playStatus\": \"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxPlayers").value(8));
    }

    @Test
    @WithMockUser
    @DisplayName("DELETE /api/parties/{codeParty} : supprime la partie (204)")
    void deleteParty_shouldReturn204() throws Exception {
        doNothing().when(partyService).deleteParty("CP20261234");

        mockMvc.perform(delete("/api/parties/CP20261234"))
                .andExpect(status().isNoContent());

        verify(partyService).deleteParty("CP20261234");
    }

    @Test
    @DisplayName("GET /api/parties : refusé sans authentification (401/403)")
    void anyEndpoint_shouldBeRefused_withoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/parties"))
                .andExpect(status().is4xxClientError());
    }
}
