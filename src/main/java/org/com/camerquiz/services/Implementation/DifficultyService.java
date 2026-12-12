package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.DifficultyRequestDTO;
import org.com.camerquiz.dto.response.QuestionResponseDTO;
import org.com.camerquiz.entities.Difficulty;
import org.com.camerquiz.mappers.DifficultyMapper;
import org.com.camerquiz.mappers.QuestionMapper;
import org.com.camerquiz.repositories.DifficultyRepository;
import org.com.camerquiz.services.Interfaces.DifficultyServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DifficultyService implements DifficultyServiceInt {

    private final DifficultyRepository difficultyRepository;
    private final DifficultyMapper difficultyMapper;
    private final QuestionMapper questionMapper;

    // ─── save ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public DifficultyRequestDTO save(DifficultyRequestDTO difficultyRequestDTO) {

        if (difficultyRepository.existsByLabelDifficultyIgnoreCase(
                difficultyRequestDTO.labelDifficulty())) {
            throw new DuplicatedRessourceException(
                    "Une difficulté « " + difficultyRequestDTO.labelDifficulty() + " » existe déjà.");
        }

        Difficulty entity = difficultyMapper.toEntity(difficultyRequestDTO);
        Difficulty saved  = difficultyRepository.save(entity);
        return new DifficultyRequestDTO(saved.getLabelDifficulty());
    }

    // ─── getDifficultyById ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DifficultyRequestDTO getDifficultyById(long idDifficulty) {

        Difficulty difficulty = difficultyRepository.findById(idDifficulty)
                .orElseThrow(() -> new RessourceException(
                        "Difficulté introuvable avec l'id : " + idDifficulty));

        return new DifficultyRequestDTO(difficulty.getLabelDifficulty());
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public DifficultyRequestDTO update(DifficultyRequestDTO difficultyRequestDTO) {

        // Cette signature ne prend pas d'id — on recherche par label exact
        Difficulty existing = difficultyRepository
                .findByLabelDifficultyIgnoreCase(difficultyRequestDTO.labelDifficulty())
                .orElseThrow(() -> new RessourceException(
                        "Difficulté introuvable : " + difficultyRequestDTO.labelDifficulty()));

        existing.setLabelDifficulty(difficultyRequestDTO.labelDifficulty());
        Difficulty saved = difficultyRepository.save(existing);
        return new DifficultyRequestDTO(saved.getLabelDifficulty());
    }

    // ─── getByLabelDifficulty ────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<DifficultyRequestDTO> getByLabelDifficulty(String labelDifficulty) {

        return difficultyRepository
                .findAllByLabelDifficultyContainingIgnoreCase(labelDifficulty)
                .stream()
                .map(d -> new DifficultyRequestDTO(d.getLabelDifficulty()))
                .toList();
    }

    // ─── deleteByLabelDifficulty ─────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteByLabelDifficulty(String labelDifficulty) {

        Difficulty difficulty = difficultyRepository
                .findByLabelDifficultyIgnoreCase(labelDifficulty)
                .orElseThrow(() -> new RessourceException(
                        "Difficulté introuvable : " + labelDifficulty));

        difficultyRepository.delete(difficulty);
    }

    // ─── deleteDifficulty ────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteDifficulty(long idDifficulty) {

        if (!difficultyRepository.existsById(idDifficulty)) {
            throw new RessourceException(
                    "Difficulté introuvable avec l'id : " + idDifficulty);
        }

        difficultyRepository.deleteById(idDifficulty);
    }

    // ─── findAllQuestion ─────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponseDTO> findAllQuestion(long idDifficulty) {

        Difficulty difficulty = difficultyRepository.findById(idDifficulty)
                .orElseThrow(() -> new RessourceException(
                        "Difficulté introuvable avec l'id : " + idDifficulty));

        return questionMapper.toDTOList(difficulty.getQuestions());
    }
}
