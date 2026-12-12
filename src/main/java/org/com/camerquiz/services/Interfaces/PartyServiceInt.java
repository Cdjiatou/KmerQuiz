package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;

import java.util.List;

public interface PartyServiceInt {

    PartyResponseDTO createParty(PartyRequestDTO partyRequestDTO);

    PartyResponseDTO getPartyById(String codeParty);

    PartyResponseDTO updateParty(String codeParty, PartyRequestDTO partyRequestDTO);

    List<PartyResponseDTO> findAll();

    void deleteParty(String codeParty);

    List<QuizResponseDTO> getQuizzesByParty(String codeParty);

    List<UserResponseDTO> findAllUserPary(String codeParty);

    List<UserResponseDTO> findAllUserParty(String codeParty);

    List<PartyResponseDTO> findAllParty();
}
