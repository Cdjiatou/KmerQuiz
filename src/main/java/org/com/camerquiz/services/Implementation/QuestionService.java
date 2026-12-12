package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.QuestionRequestDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.dto.response.ResponseResponseDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;
import org.com.camerquiz.entities.Category;
import org.com.camerquiz.entities.Difficulty;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.mappers.ResponseMapper;
import org.com.camerquiz.mappers.RessourceMapper;
import org.com.camerquiz.repositories.CategoryRepository;
import org.com.camerquiz.repositories.DifficultyRepository;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.services.Interfaces.QuestionServiceInt;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService implements QuestionServiceInt {

    private final QuestionParty questionRepository;
    private final QuestionMapper questionMapper;
    private final ResponseMapper responseMapper;
    private final RessourceMapper ressourceMapper;
    private final DifficultyRepository difficultyRepository;
    private final CategoryRepository categoryRepository;

    // ─── createQuestion ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public QuestionResponseDTO createQuestion(QuestionRequestDTO questionRequestDTO) {

        Question question = questionMapper.toEntity(questionRequestDTO);

        // Rattachement de la difficulté
        if (questionRequestDTO.idDifficulty() != null) {
            Difficulty difficulty = difficultyRepository
                    .findById(questionRequestDTO.idDifficulty())
                    .orElseThrow(() -> new RessourceException(
                            "Difficulté introuvable : " + questionRequestDTO.idDifficulty()));
            question.setDifficulty(difficulty);
        }

        // Rattachement des catégories
        if (questionRequestDTO.IdCategory() != null && !questionRequestDTO.IdCategory().isEmpty()) {
            List<Category> categories = questionRequestDTO.IdCategory()
                    .stream()
                    .map(id -> categoryRepository.findById(id)
                            .orElseThrow(() -> new RessourceException(
                                    "Catégorie introuvable : " + id)))
                    .toList();
            question.setCategories(categories);
        }

        return questionMapper.toDTO(questionRepository.save(question));
    }

    // ─── getQuestionById ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public QuestionResponseDTO getQuestionById(long idQuestion) {

        Question question = questionRepository.findById(idQuestion)
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable avec l'id : " + idQuestion));

        return questionMapper.toDTO(question);
    }

    // ─── updateQuestion ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public QuestionResponseDTO updateQuestion(long idQuestion, QuestionRequestDTO questionRequestDTO) {

        Question existing = questionRepository.findById(idQuestion)
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable avec l'id : " + idQuestion));

        existing.setQuestionText1(questionRequestDTO.questionText1());
        existing.setQuestionText2(questionRequestDTO.questionText2());
        existing.setQuestionText3(questionRequestDTO.questionText3());
        existing.setDurationQuestion(questionRequestDTO.durationQuestion());

        if (questionRequestDTO.idDifficulty() != null) {
            Difficulty difficulty = difficultyRepository
                    .findById(questionRequestDTO.idDifficulty())
                    .orElseThrow(() -> new RessourceException(
                            "Difficulté introuvable : " + questionRequestDTO.idDifficulty()));
            existing.setDifficulty(difficulty);
        }

        if (questionRequestDTO.IdCategory() != null && !questionRequestDTO.IdCategory().isEmpty()) {
            List<Category> categories = questionRequestDTO.IdCategory()
                    .stream()
                    .map(id -> categoryRepository.findById(id)
                            .orElseThrow(() -> new RessourceException(
                                    "Catégorie introuvable : " + id)))
                    .toList();
            existing.setCategories(categories);
        }

        return questionMapper.toDTO(questionRepository.save(existing));
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> findAll() {
        return questionMapper.toDTOList(questionRepository.findAll());
    }

    // ─── deleteQuestion ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteQuestion(long idQuestion) {

        if (!questionRepository.existsById(idQuestion)) {
            throw new RessourceException("Question introuvable avec l'id : " + idQuestion);
        }

        questionRepository.deleteById(idQuestion);
    }

    // ─── getResponses ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ResponseResponseDTO> getResponses(long idQuestion) {

        Question question = questionRepository.findById(idQuestion)
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable avec l'id : " + idQuestion));

        return responseMapper.toDTOList(question.getResponses());
    }

    // ─── getRessources ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> getRessources(long idQuestion) {

        Question question = questionRepository.findById(idQuestion)
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable avec l'id : " + idQuestion));

        return ressourceMapper.toDTOList(question.getRessources());
    }

    // ─── getAllLabelQuestion ──────────────────────────────────────────────────
    // Retourne tous les textes (labels) d'une question selon son id

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllLabelQuestion(long idQuestion) {

        Question question = questionRepository.findById(idQuestion)
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable avec l'id : " + idQuestion));

        return List.of(
                question.getQuestionText1(),
                question.getQuestionText2() != null ? question.getQuestionText2() : "",
                question.getQuestionText3() != null ? question.getQuestionText3() : ""
        ).stream()
                .filter(s -> !s.isBlank())
                .toList();
    }
}
