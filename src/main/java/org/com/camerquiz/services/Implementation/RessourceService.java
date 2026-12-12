package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.RessourceRequestDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;
import org.com.camerquiz.entities.Gain;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.entities.Ressource;
import org.com.camerquiz.mappers.RessourceMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.repositories.RessourceRepository;
import org.com.camerquiz.services.Interfaces.RessourceServiceInt;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RessourceService implements RessourceServiceInt {

    private final RessourceRepository ressourceRepository;
    private final RessourceMapper ressourceMapper;
    private final QuestionParty questionRepository;
    private final GainRepository gainRepository;



    @Override
    @Transactional
    public RessourceResponseDTO createRessource(RessourceRequestDTO ressourceRequestDTO) {

        Ressource ressource = ressourceMapper.toEntity(ressourceRequestDTO);


        if (ressourceRequestDTO.IdQuestion() != null) {

            Question question = questionRepository

                    .findById(ressourceRequestDTO.IdQuestion())

                    .orElseThrow(() -> new RessourceException(
                            "Question introuvable : " + ressourceRequestDTO.IdQuestion()));
            ressource.setQuestion(question);
        }



        if (ressourceRequestDTO.IdGain() != null && !ressourceRequestDTO.IdGain().isBlank()) {
            Gain gain = gainRepository.

                    findById(ressourceRequestDTO.IdGain())

                    .orElseThrow(() -> new RessourceException(

                            "Gain introuvable : " + ressourceRequestDTO.IdGain()));

            ressource.setGain(gain);
        }

        return ressourceMapper.toDTO(ressourceRepository.save(ressource));
    }




    @Override
    @Transactional(readOnly = true)
    public RessourceResponseDTO getRessourceById(long idRessource) {

        Ressource ressource = ressourceRepository.findById(idRessource)

                .orElseThrow(() -> new RessourceException(

                        "Ressource introuvable avec l'id : " + idRessource));

        return ressourceMapper.toDTO(ressource);
    }




    @Override
    @Transactional
    public RessourceResponseDTO updateRessource(long idRessource, RessourceRequestDTO ressourceRequestDTO) {

        Ressource existing = ressourceRepository.findById(idRessource)
                .orElseThrow(() -> new RessourceException(

                        "Ressource introuvable avec l'id : " + idRessource));


        existing.setNomRessource(ressourceRequestDTO.nomRessource());

        existing.setDescriptionRessource(ressourceRequestDTO.descriptionRessource());

        existing.setUrlRessource(ressourceRequestDTO.urlRessource());

        existing.setTypeRessource(ressourceRequestDTO.typeRessource());

        if (ressourceRequestDTO.IdQuestion() != null) {

            Question question = questionRepository.findById(ressourceRequestDTO.IdQuestion())

                    .orElseThrow(() -> new RessourceException(

                            "Question introuvable : " + ressourceRequestDTO.IdQuestion()));
            existing.setQuestion(question);
        }



        if (ressourceRequestDTO.IdGain() != null && !ressourceRequestDTO.IdGain().isBlank()) {

            Gain gain = gainRepository.findById(ressourceRequestDTO.IdGain())

                    .orElseThrow(() -> new RessourceException(

                            "Gain introuvable : " + ressourceRequestDTO.IdGain()));

            existing.setGain(gain);
        }

        return ressourceMapper.toDTO(ressourceRepository.save(existing));
    }



    @Override
    @Transactional(readOnly = true)
    public List<RessourceResponseDTO> findAll() {

        return ressourceMapper
                .toDTOList(ressourceRepository
                        .findAll());
    }





    @Override
    @Transactional
    public void deleteRessource(long idRessource) {

        if (!ressourceRepository.existsById(idRessource)) {
            throw new RessourceException("Ressource introuvable avec l'id : " + idRessource);
        }

        ressourceRepository
                .deleteById(idRessource);
    }
}
