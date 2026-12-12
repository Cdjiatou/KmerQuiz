package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.GainRequestDTO;
import org.com.camerquiz.dto.response.GainResponseDTO;
import org.com.camerquiz.dto.response.RessourceResponseDTO;

import java.util.List;

public interface GainServiceInt {

    GainResponseDTO save(GainRequestDTO gainRequestDTO);



    GainResponseDTO getGainById(String idGain);



    GainResponseDTO update(String idGain, GainRequestDTO gainRequestDTO);



    List<GainResponseDTO> findAll();



   List<RessourceResponseDTO> getAllRessourceByIdGain(String idGain);


    List<GainResponseDTO> findByNom(String nomGain);



    List<GainResponseDTO> getGainByTypeGain( String typeGain);



    void delete(String idGain);
}
