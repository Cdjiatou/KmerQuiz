package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.ResponseRequestDTO;
import org.com.camerquiz.dto.response.ResponseResponseDTO;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.entities.Response;
import org.com.camerquiz.mappers.ResponseMapper;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.repositories.ResponseRepository;
import org.com.camerquiz.services.Interfaces.ResponseServiceInt;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResponseService implements ResponseServiceInt {

    private final ResponseRepository responseRepository;
    private final ResponseMapper responseMapper;
    private final QuestionParty questionRepository;

    // ─── createResponse ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public ResponseResponseDTO createResponse(ResponseRequestDTO responseRequestDTO) {

        Question question = questionRepository.findById(responseRequestDTO.questionId())
                .orElseThrow(() -> new RessourceException(
                        "Question introuvable : " + responseRequestDTO.questionId()));

        Response response = responseMapper.toEntity(responseRequestDTO);
        response.setQuestion(question);

        return responseMapper.toDTO(responseRepository.save(response));
    }

    // ─── getResponseById ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ResponseResponseDTO getResponseById(long idResponse) {

        Response response = responseRepository.findById(idResponse)
                .orElseThrow(() -> new RessourceException(
                        "Réponse introuvable avec l'id : " + idResponse));

        return responseMapper.toDTO(response);
    }

    // ─── updateResponse ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public ResponseResponseDTO updateResponse(long idResponse, ResponseRequestDTO responseRequestDTO) {

        Response existing = responseRepository.findById(idResponse)
                .orElseThrow(() -> new RessourceException(
                        "Réponse introuvable avec l'id : " + idResponse));

        existing.setLabelReponse(responseRequestDTO.labelReponse());

        // Mise à jour de la question si nécessaire
        if (existing.getQuestion() == null
                || existing.getQuestion().getIdQuestion() != responseRequestDTO.questionId()) {

            Question question = questionRepository.findById(responseRequestDTO.questionId())
                    .orElseThrow(() -> new RessourceException(
                            "Question introuvable : " + responseRequestDTO.questionId()));
            existing.setQuestion(question);
        }

        return responseMapper.toDTO(responseRepository.save(existing));
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ResponseResponseDTO> findAll() {
        return responseMapper.toDTOList(responseRepository.findAll());
    }

    @Override
    public ResponseRequestDTO getByLabelResponse(String labelResponse) {
        return null;
    }

    // ─── deleteResponse ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteResponse(long idResponse) {

        if (!responseRepository.existsById(idResponse)) {
            throw new RessourceException("Réponse introuvable avec l'id : " + idResponse);
        }

        responseRepository.deleteById(idResponse);
    }
}
