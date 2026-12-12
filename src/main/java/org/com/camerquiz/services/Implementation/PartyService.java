package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.entities.Party;
import org.com.camerquiz.entities.UserParty;
import org.com.camerquiz.mappers.PartyMapper;
import org.com.camerquiz.mappers.QuizMapper;
import org.com.camerquiz.mappers.UserMapper;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.UserPartyRepository;
import org.com.camerquiz.services.Interfaces.PartyServiceInt;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.CodePartyGenerator;
import org.com.camerquiz.utils.PlayStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PartyService implements PartyServiceInt {

    private final PartyRepository partyRepository;
    private final PartyMapper partyMapper;
    private final QuizMapper quizMapper;
    private final UserPartyRepository userPartyRepository;
    private final UserMapper userMapper;
    private final CodePartyGenerator codePartyGenerator;

    // ─── createParty ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public PartyResponseDTO createParty(PartyRequestDTO partyRequestDTO) {
        Party party = partyMapper.toEntity(partyRequestDTO);

        party.setCodeParty(codePartyGenerator.generateCodeParty());

        if (party.getCreatedDate() == null) {
            party.setCreatedDate(new Date());
        }

        if (party.getPlayStatus() == null) {
            party.setPlayStatus(partyRequestDTO.playStatus() != null ? partyRequestDTO.playStatus() : PlayStatus.IN_STANDBY);
        }

        return partyMapper.toDTO(partyRepository.save(party));
    }

    // ─── getPartyById ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PartyResponseDTO getPartyById(String codeParty) {
        Party party = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceException(
                        "Partie introuvable avec le code : " + codeParty));

        return partyMapper.toDTO(party);
    }

    // ─── updateParty ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public PartyResponseDTO updateParty(String codeParty, PartyRequestDTO partyRequestDTO) {
        Party existing = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceException(
                        "Partie introuvable avec le code : " + codeParty));

        if (partyRequestDTO.maxPlayers() > 0) {
            existing.setMaxPlayers(partyRequestDTO.maxPlayers());
        }

        if (partyRequestDTO.playStatus() != null) {
            existing.setPlayStatus(partyRequestDTO.playStatus());
        }

        return partyMapper.toDTO(partyRepository.save(existing));
    }

    // ─── findAll ──────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<PartyResponseDTO> findAll() {
        return partyMapper.toDTOList(partyRepository.findAll());
    }

    // ─── findAllParty (alias) ─────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<PartyResponseDTO> findAllParty() {
        return findAll();
    }

    // ─── deleteParty ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteParty(String codeParty) {
        if (!partyRepository.existsById(codeParty)) {
            throw new RessourceException("Partie introuvable avec le code : " + codeParty);
        }

        List<UserParty> userParties = userPartyRepository.findUserPartiesByCodeParty(codeParty);
        if (userParties != null && !userParties.isEmpty()) {
            userPartyRepository.deleteAll(userParties);
        }

        partyRepository.deleteById(codeParty);
    }

    // ─── getQuizzesByParty ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<QuizResponseDTO> getQuizzesByParty(String codeParty) {
        Party party = partyRepository.findById(codeParty)
                .orElseThrow(() -> new RessourceException(
                        "Partie introuvable avec le code : " + codeParty));

        if (party.getQuizzes() == null) {
            return List.of();
        }

        return quizMapper.toDTOList(party.getQuizzes());
    }

    // ─── findAllUserParty ─────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAllUserParty(String codeParty) {
        if (!partyRepository.existsById(codeParty)) {
            throw new RessourceException("Partie introuvable avec le code : " + codeParty);
        }

        List<UserParty> userParties = userPartyRepository.findUserPartiesByCodeParty(codeParty);
        if (userParties == null) {
            return List.of();
        }

        return userParties.stream()
                .filter(up -> up.getUser() != null)
                .map(up -> userMapper.toDTO(up.getUser()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAllUserPary(String codeParty) {
        return findAllUserParty(codeParty);
    }
}
