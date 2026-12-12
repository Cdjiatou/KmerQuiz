package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.GainRequestDTO;
import org.com.camerquiz.dto.response.GainResponseDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;
import org.com.camerquiz.entities.Gain;
import org.com.camerquiz.mappers.GainMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.services.Interfaces.GainServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GainService implements GainServiceInt {

    private final GainRepository gainRepository;

    private final GainMapper gainMapper;





    @Override
    @Transactional
    public GainResponseDTO save(GainRequestDTO gainRequestDTO) {

        if (gainRepository.existsById(gainRequestDTO.idGain())) {

            throw new DuplicatedRessourceException(

                    "Un gain avec l'id « " + gainRequestDTO.idGain() + " » existe déjà.");
        }



        boolean nomTaken = gainRepository.findAll()
                .stream()

                .anyMatch(g -> g.getNomGain().equalsIgnoreCase(gainRequestDTO.nomGain()));

        if (nomTaken) {

            throw new DuplicatedRessourceException(

                    "Un gain avec le nom « " + gainRequestDTO.nomGain() + " » existe déjà.");
        }



        Gain entity = gainMapper.toEntity(gainRequestDTO);

        Gain saved  = gainRepository.save(entity);

        return gainMapper.toDTO(saved);
    }



    @Override
    @Transactional(readOnly = true)
    public GainResponseDTO getGainById(String idGain) {

        Gain gain = gainRepository.findById(idGain)

                .orElseThrow(() -> new RessourceException(

                        "Gain introuvable avec l'id : " + idGain));

        return gainMapper.toDTO(gain);
    }




    @Override
    @Transactional
    public GainResponseDTO update(String idGain, GainRequestDTO gainRequestDTO) {

        Gain existing = gainRepository.findById(idGain)

                .orElseThrow(() -> new RessourceException(

                        "Gain introuvable avec l'id : " + idGain));



        boolean nomTaken = gainRepository.findAll()
                .stream()

                .anyMatch(g -> !g.getIdGain().equals(idGain)

                        && g.getNomGain().equalsIgnoreCase(gainRequestDTO.nomGain()));

        if (nomTaken) {
            throw new DuplicatedRessourceException(

                    "Un autre gain porte déjà le nom « " + gainRequestDTO.nomGain() + " ».");
        }

        existing.setNomGain(gainRequestDTO.nomGain());

        existing.setTypeGain(gainRequestDTO.typeGain());

        existing.setScoreMin(gainRequestDTO.scoreMin());

        return gainMapper.toDTO(gainRepository.save(existing));
    }



    @Override
    @Transactional(readOnly = true)
    public List<GainResponseDTO> findAll() {

        return gainMapper.toDTOList(gainRepository.findAll());
    }

    @Override
    public List<RessourceResponseDTO> getAllRessourceByIdGain(String idGain) {
        return List.of();
    }


    @Override
    @Transactional(readOnly = true)
    public List<GainResponseDTO> findByNom(String nom) {

        return gainRepository.findAll()

                .stream()

                .filter(g -> g.getNomGain().toLowerCase().contains(nom.toLowerCase()))

                .map(gainMapper::toDTO)

                .toList();
    }

    @Override
    public List<GainResponseDTO> getGainByTypeGain(String typeGain) {
        return List.of();
    }


    @Override
    @Transactional
    public void delete(String idGain) {

        if (!gainRepository.existsById(idGain)) {

            throw new RessourceException("Gain introuvable avec l'id : " + idGain);
        }

        gainRepository.deleteById(idGain);
    }
}
