package org.com.camerquiz;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CamerquizApplicationTests {

    @Test
    @DisplayName("Le contexte Spring Boot doit démarrer sur H2 sans PostgreSQL")
    void contextLoads() {
    }
}
