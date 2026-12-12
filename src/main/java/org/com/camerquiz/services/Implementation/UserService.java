package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserGainResponseDTO;
import org.com.camerquiz.dto.response.UserPartyResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.entities.UserGain;
import org.com.camerquiz.entities.UserParty;
import org.com.camerquiz.mappers.UserGainMapper;
import org.com.camerquiz.mappers.UserMapper;
import org.com.camerquiz.mappers.UserPartyMapper;
import org.com.camerquiz.repositories.GainRepository;
import org.com.camerquiz.repositories.PartyRepository;
import org.com.camerquiz.repositories.UserGainRepository;
import org.com.camerquiz.repositories.UserPartyRepository;
import org.com.camerquiz.repositories.UserRepository;
import org.com.camerquiz.services.Interfaces.UserServiceInt;
import org.com.camerquiz.services.exception.DuplicatedRessourceException;
import org.com.camerquiz.services.exception.RessourceException;
import org.com.camerquiz.utils.Generator;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserServiceInt {

    private final UserRepository userRepository;


    private final Generator generator;


    private final UserMapper userMapper;


    private final GainRepository gainRepository;


    private final PartyRepository partyRepository;


    private final UserGainRepository userGainRepository;


    private final UserPartyRepository userPartyRepository;


    private final UserGainMapper userGainMapper;


    private final UserPartyMapper userPartyMapper;


    private final PasswordEncoder passwordEncoder;



    @Override
    @Transactional
    public UserResponseDTO createdUser(UserRequestDTO userRequestDTO) {


        if (userRepository.existsByPseudo(userRequestDTO.pseudo())

                || userRepository.existsByEmailUser(userRequestDTO.emailUser())) {

            throw new DuplicatedRessourceException("Un utilisateur avec ce pseudo ou cet email existe déjà.");
        }

        User user = userMapper.toEntity(userRequestDTO);


        user.setPassword(passwordEncoder.encode(userRequestDTO.password()));

        // Sécurité : toute création standard attribue le rôle PLAYER (pas d'auto-promotion ADMIN)
        UserRole role = UserRole.PLAYER;

        user.setUserRole(role);


        user.setUserStatus(UserStatus.ACTIVE);

        user.setInscriptionDateUser(new Date());


        user.setIdUser(generator.generateUserId(role));

        User saved = userRepository.save(user);



        return userMapper.toDTO(saved);




    }




    @Override
    @Transactional
    public UserResponseDTO updatedUser(String idUser, UserRequestDTO userRequestDTO) {

        User existing = userRepository.findById(idUser)
                .orElseThrow(() -> new RessourceException("Utilisateur introuvable : " + idUser));



        if (!existing.getPseudo().equals(userRequestDTO.pseudo())

                && userRepository.existsByPseudo(userRequestDTO.pseudo())) {

            throw new DuplicatedRessourceException("Ce pseudo est déjà utilisé.");
        }


        if (!existing.getEmailUser().equals(userRequestDTO.emailUser())

                && userRepository.existsByEmailUser(userRequestDTO.emailUser())) {

            throw new DuplicatedRessourceException("Cet email est déjà utilisé.");
        }

        existing.setEmailUser(userRequestDTO.emailUser());
        existing.setPhoneUser(userRequestDTO.phoneUser());
        existing.setPseudo(userRequestDTO.pseudo());
        existing.setAvatarUser(userRequestDTO.avatarUser());
        if (userRequestDTO.password() != null && !userRequestDTO.password().isBlank()) {
            existing.setPassword(passwordEncoder.encode(userRequestDTO.password()));
        }

        User saved = userRepository.save(existing);

        return userMapper.toDTO(saved);
    }




    @Override
    @Transactional(readOnly = true)

    public UserResponseDTO findUserById(String idUser) {

        User user = userRepository.findById(idUser)

                .orElseThrow(() -> new RessourceException("Utilisateur introuvable : " + idUser));

        return userMapper.toDTO(user);
    }


//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponseDTO findAllUserByToken(String token) {
//
//        return userMapper.toDTO(userRepository.f(token));
//    }




    @Override
    @Transactional
    public void deleteUserById(String idUser) {

        User user = userRepository.findById(idUser)

                .orElseThrow(() -> new RessourceException("Utilisateur introuvable : " + idUser));

        boolean hasGains   = userGainRepository.existsByIdUser(idUser);

        boolean hasParties = userPartyRepository.existsByIdUser(idUser);

        if (!hasGains && !hasParties) {


            userRepository.deleteById(idUser);

            log.info("Suppression d'utilisateur ");
        } else {


            user.setUserStatus(UserStatus.SUSPEND);

            userRepository.save(user);
        }
    }




    @Override
    @Transactional(readOnly = true)
    public int calculScore(String idUser) {



        if (!userRepository.existsById(idUser)) {

            throw new RessourceException("Utilisateur introuvable : " + idUser);
        }

        List<UserParty> userParties = userPartyRepository.findUserPartiesByIdUser(idUser);

        return userParties.stream()

                .mapToInt(up -> (int) up.getScorePlayer())

                .sum();
    }



    @Override
    @Transactional(readOnly = true)
    public List<UserGainResponseDTO> getGainHistory(String idUser) {

        if (!userRepository.existsById(idUser)) {

            throw new RessourceException("Utilisateur introuvable : " + idUser);

        }

        List<UserGain> userGains = userGainRepository.findUserGainByIdUser(idUser);

        return userGainMapper.toDTOList(userGains);
    }



    @Override
    @Transactional(readOnly = true)
    public List<UserPartyResponseDTO> getAllparty(String idUser) {

        if (!userRepository.existsById(idUser)) {

            throw new RessourceException("Utilisateur introuvable : " + idUser);
        }

        return userPartyMapper.toDTOList(userPartyRepository.findUserPartiesByIdUser(idUser));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAllUsers() {
        return userMapper.toDTOList(userRepository.findAll());
    }

    @Override
    public UserResponseDTO findByPseudo(String pseudo) {
        User user = userRepository.findUserByPseudo(pseudo)
                .orElseThrow(() -> new RessourceException("Utilisateur introuvable : " + pseudo));

        return userMapper.toDTO(user);
    }


}
