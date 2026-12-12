package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.com.camerquiz.dto.request.QuizRequestDTO;
import org.com.camerquiz.dto.response.QuizQuestionResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.entities.Party;
import org.com.camerquiz.entities.Quiz;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.mappers.QuizMapper;
import org.com.camerquiz.mappers.QuizQuestionMapper;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.QuizRepository;
import org.com.camerquiz.repositories.UserRepository;
import org.com.camerquiz.services.Interfaces.QuizServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.PlayStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;


@Slf4j

@Service

@RequiredArgsConstructor

public class QuizService implements QuizServiceInt {

    private final QuizRepository quizRepository;



    private final QuizMapper quizMapper;


    private final QuizQuestionMapper quizQuestionMapper;


    private final UserRepository userRepository;


    private final PartyRepository partyRepository;

    // ─── createQuiz ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public QuizResponseDTO createQuiz(QuizRequestDTO quizRequestDTO, String idUser) {


        log.debug("Création d'un quiz titre='{}'" +

                " codeParty={}",

                quizRequestDTO.titleQuiz(),

                quizRequestDTO.codeParty());

        User user = userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceException(
                        "Utilisateur introuvable : " + idUser));

        Party party = partyRepository.findById(quizRequestDTO.codeParty())
                .orElseThrow(() -> new RessourceException(
                        "Partie introuvable avec le code : " + quizRequestDTO.codeParty()));

        Quiz quiz = quizMapper.toEntity(quizRequestDTO);
        quiz.setUser(user);
        quiz.setParty(party);
        quiz.setValidatedQuiz(false);
        quiz.setQuizStatus(PlayStatus.IN_STANDBY);

        return quizMapper.toDTO(quizRepository.save(quiz));
    }



    @Override
    @Transactional(readOnly = true)
    public QuizResponseDTO getQuizById(long idQuiz) {

        Quiz quiz = quizRepository.findById(idQuiz)
                .orElseThrow(() -> new RessourceException(
                        "Quiz introuvable avec l'id : " + idQuiz));

        return quizMapper.toDTO(quiz);
    }



    @Override
    @Transactional
    public QuizResponseDTO updateQuiz(long idQuiz, QuizRequestDTO quizRequestDTO) {

        Quiz existing = quizRepository.findById(idQuiz)
                .orElseThrow(() -> new RessourceException(
                        "Quiz introuvable avec l'id : " + idQuiz));

        existing.setTitleQuiz(quizRequestDTO.titleQuiz());
        existing.setDescriptionQuiz(quizRequestDTO.descriptionQuiz());
        existing.setBeginDateQuiz(quizRequestDTO.beginDateQuiz());
        existing.setEndDateQuiz(quizRequestDTO.endDateQuiz());
        existing.setTotalScoreQuiz(quizRequestDTO.totalScoreQuiz());
        existing.setMinScoreSquiz(quizRequestDTO.minScoreSquiz());
        existing.setDurationGame(quizRequestDTO.durationGame());
        existing.setNberOfQuestionQuiz(quizRequestDTO.nberOfQuestionQuiz());

        // Mise à jour de la partie si elle change
        if (quizRequestDTO.codeParty() != null) {
            Party party = partyRepository.findById(quizRequestDTO.codeParty())
                    .orElseThrow(() -> new RessourceException(
                            "Partie introuvable avec le code : " + quizRequestDTO.codeParty()));
            existing.setParty(party);
        }

        return quizMapper.toDTO(quizRepository.save(existing));
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuizResponseDTO> findAll() {
        return quizMapper.toDTOList(quizRepository.findAll());
    }

    @Override
    public List<QuizRequestDTO> findAllByEndDate(Date endDateQuiz) {
        return List.of();
    }

    // ─── findByUser ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuizResponseDTO> findByUser(String idUser) {

        if (!userRepository.existsById(idUser)) {
            throw new RessourceException("Utilisateur introuvable : " + idUser);
        }

        return quizRepository.findAll()
                .stream()
                .filter(q -> q.getUser() != null
                        && q.getUser().getIdUser().equals(idUser))
                .map(quizMapper::toDTO)
                .toList();
    }

    // ─── deleteQuiz ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteQuiz(long idQuiz) {

        if (!quizRepository.existsById(idQuiz)) {
            throw new RessourceException("Quiz introuvable avec l'id : " + idQuiz);
        }

        quizRepository.deleteById(idQuiz);

        log.info("Quiz supprimé idQuiz={}", idQuiz);
    }

    // ─── validateQuiz ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public QuizResponseDTO validateQuiz(long idQuiz) {

        Quiz quiz = quizRepository.findById(idQuiz)
                .orElseThrow(() -> new RessourceException(
                        "Quiz introuvable avec l'id : " + idQuiz));

        if (quiz.isValidatedQuiz()) {
            throw new DuplicatedRessourceException("Ce quiz est déjà validé : " + idQuiz);
        }

        if (quiz.getQuizStatus() == PlayStatus.FINISH) {
            throw new IllegalArgumentException("Un quiz terminé ne peut plus être validé.");
        }

        if (quiz.getMinScoreSquiz() > quiz.getTotalScoreQuiz()) {
            throw new IllegalArgumentException("Le score minimal doit être inférieur ou égal au score total.");
        }

        quiz.setValidatedQuiz(true);
        quiz.setQuizStatus(PlayStatus.IN_PROGRESS);

        return quizMapper.toDTO(quizRepository.save(quiz));
    }

    // ─── getQuestions ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuizQuestionResponseDTO> getQuestions(long idQuiz) {

        Quiz quiz = quizRepository.findById(idQuiz)
                .orElseThrow(() -> new RessourceException(
                        "Quiz introuvable avec l'id : " + idQuiz));

        return quizQuestionMapper.toDTOList(quiz.getQuizQuestions());
    }
}
