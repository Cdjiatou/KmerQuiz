package org.com.camerquiz;

import com.jayway.jsonpath.JsonPath;
import org.com.camerquiz.security.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIT {

    @Autowired
    MockMvc mockMvc;

    private static final String OTHER_SECRET = "YXV0cmUtc2VjcmV0LXBvdXItdGVzdGVyLXNpZ25hdHVyZSEh";

    private String registerBody(String pseudo, String email, String roleJson) {
        return """
                {
                  "pseudo": "%s",
                  "emailUser": "%s",
                  "phoneUser": "699123456",
                  "password": "Secret#2026",
                  "avatarUser": "avatar.png"%s
                }
                """.formatted(pseudo, email, roleJson);
    }

    @Test
    @DisplayName("Aucun jeton : GET /api/v1/users → 401 ou 403")
    void noToken_shouldBeRejected() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Jeton signé avec une autre clé : GET /api/v1/users → 401 ou 403")
    void tokenWithOtherKey_shouldBeRejected() throws Exception {
        JwtService otherJwt = new JwtService(OTHER_SECRET, 60_000);
        String badToken = otherJwt.generateToken("secUser01");

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Bearer " + badToken))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("En-tête sans préfixe Bearer : GET /api/v1/users → 401 ou 403")
    void headerWithoutBearer_shouldBeRejected() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Token abc123"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Mauvais mot de passe : POST /api/v1/auth/login → 401")
    void wrongPassword_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("secUser01", "sec1@estlc.cm", "")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pseudo\":\"secUser01\",\"password\":\"WrongPass\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Pseudo déjà utilisé : POST /api/v1/auth/register → 409")
    void duplicatePseudo_shouldReturn409() throws Exception {
        String body = registerBody("secUser02", "sec2@estlc.cm", "");
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("secUser02", "other2@estlc.cm", "")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Inscription publique avec userRole=ADMIN : retourne 201 avec PLAYER")
    void publicRegisterWithAdminRole_shouldForcePlayer() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("secUser03", "sec3@estlc.cm", ",\"userRole\":\"ADMIN\"")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.userRole").value("PLAYER"));
    }

    @Test
    @DisplayName("Un PLAYER supprime un utilisateur : DELETE /api/v1/users/{id} → 403")
    void playerDeletingUser_shouldReturn403() throws Exception {
        String res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("secUser04", "sec4@estlc.cm", "")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(res, "$.token");
        String idUser = JsonPath.read(res, "$.user.idUser");

        mockMvc.perform(delete("/api/v1/users/" + idUser)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Un PLAYER valide un quiz : PATCH /api/v1/quizzes/1/validate → 403")
    void playerValidatingQuiz_shouldReturn403() throws Exception {
        String res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("secUser05", "sec5@estlc.cm", "")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(res, "$.token");

        mockMvc.perform(patch("/api/v1/quizzes/1/validate")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
