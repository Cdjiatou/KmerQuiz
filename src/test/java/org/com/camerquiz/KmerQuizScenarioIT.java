package org.com.camerquiz;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class KmerQuizScenarioIT {

    @Autowired
    MockMvc mockMvc;

    private static final String REGISTER = """
            {
              "pseudo": "joueur237",
              "emailUser": "joueur237@estlc.cm",
              "phoneUser": "699123456",
              "password": "Secret#2026",
              "avatarUser": "avatar.png"
            }
            """;

    @Test
    @DisplayName("Scénario complet : inscription → création de partie → création de quiz → consultation")
    void fullScenario() throws Exception {
        // 1. Inscription
        String reg = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.userRole").value("PLAYER"))
                .andReturn().getResponse().getContentAsString();

        String token = JsonPath.read(reg, "$.token");

        // 2. Création d'une partie
        String party = mockMvc.perform(post("/api/v1/parties")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maxPlayers\":4,\"playStatus\":\"IN_STANDBY\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String codeParty = JsonPath.read(party, "$.codeParty");

        // 3. Création d'un quiz
        String quiz = """
                {
                  "titleQuiz": "Capitales africaines",
                  "descriptionQuiz": "Géographie",
                  "beginDateQuiz": "01-01-2099 10:00:00",
                  "endDateQuiz": "02-01-2099 10:00:00",
                  "totalScoreQuiz": 100,
                  "minScoreSquiz": 40,
                  "durationGame": 15,
                  "nberOfQuestionQuiz": 10,
                  "codeParty": "%s"
                }
                """.formatted(codeParty);

        mockMvc.perform(post("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quiz))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quizStatus").value("IN_STANDBY"));

        // 4. Liste des quiz
        mockMvc.perform(get("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titleQuiz").value("Capitales africaines"));
    }
}
