package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserGainResponseDTO;
import org.com.camerquiz.dto.response.UserPartyResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;

import java.util.List;

public interface UserServiceInt {

    UserResponseDTO createdUser(UserRequestDTO userRequestDTO);

    UserResponseDTO updatedUser(String idUser, UserRequestDTO userRequestDTO);

    UserResponseDTO findUserById(String idUser);

    //UserResponseDTO findAllUserByToken(String token);

    void deleteUserById(String idUser);

    int calculScore(String idUser);

    List<UserGainResponseDTO> getGainHistory(String idUser);

    List<UserPartyResponseDTO> getAllparty(String idUser);

    List<UserResponseDTO> findAllUsers();

    UserResponseDTO findByPseudo(String pseudo);
}
