package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Party;
import org.com.camerquiz.entities.Quiz;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.utils.PlayStatus;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class QuizRepositoryTest {

    @Autowired
    QuizRepository quizRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PartyRepository partyRepository;

    private Date endDate1;
    private Date endDate2;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setIdUser("PYR2026000010");
        user.setPseudo("testUser10");
        user.setEmailUser("user10@estlc.cm");
        user.setPhoneUser("699123456");
        user.setPassword("hash");
        user.setAvatarUser("avatar.png");
        user.setInscriptionDateUser(new Date());
        user.setUserRole(UserRole.PLAYER);
        user.setUserStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        Party party1 = new Party();
        party1.setCodeParty("PARTY-A");
        party1.setCreatedDate(new Date());
        party1.setMaxPlayers(4);
        party1.setPlayStatus(PlayStatus.IN_STANDBY);

        Party party2 = new Party();
        party2.setCodeParty("PARTY-B");
        party2.setCreatedDate(new Date());
        party2.setMaxPlayers(4);
        party2.setPlayStatus(PlayStatus.IN_STANDBY);
        partyRepository.saveAll(List.of(party1, party2));

        Date now = new Date();
        endDate1 = new Date(now.getTime() + 3_600_000L);
        endDate2 = new Date(now.getTime() + 7_200_000L);

        quizRepository.saveAll(List.of(
                quiz("Quiz 1", user, party1, now, endDate1),
                quiz("Quiz 2", user, party1, now, endDate2),
                quiz("Quiz 3", user, party2, now, endDate1)
        ));
    }

    private Quiz quiz(String title, User user, Party party, Date begin, Date end) {
        Quiz q = new Quiz();
        q.setTitleQuiz(title);
        q.setBeginDateQuiz(begin);
        q.setEndDateQuiz(end);
        q.setTotalScoreQuiz(100);
        q.setMinScoreSquiz(50);
        q.setDurationGame(15);
        q.setNberOfQuestionQuiz(10);
        q.setQuizStatus(PlayStatus.IN_STANDBY);
        q.setValidatedQuiz(false);
        q.setUser(user);
        q.setParty(party);
        return q;
    }

    @Test
    @DisplayName("findAllByParty_CodeParty : retourne uniquement les quiz de la partie demandée")
    void findAllByPartyCodeParty_shouldReturnMatchingQuizzes() {
        List<Quiz> result = quizRepository.findAllByParty_CodeParty("PARTY-A");

        assertThat(result)
                .extracting(Quiz::getTitleQuiz)
                .containsExactlyInAnyOrder("Quiz 1", "Quiz 2");
    }

    @Test
    @DisplayName("findAllByEndDateQuiz : filtre les quiz par date de fin")
    void findAllByEndDateQuiz_shouldReturnMatchingQuizzes() {
        List<Quiz> result = quizRepository.findAllByEndDateQuiz(endDate1);

        assertThat(result)
                .extracting(Quiz::getTitleQuiz)
                .containsExactlyInAnyOrder("Quiz 1", "Quiz 3");
    }
}
