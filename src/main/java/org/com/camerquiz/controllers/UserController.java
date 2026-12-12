package org.com.camerquiz.controllers;

import jakarta.validation.Valid;


import lombok.RequiredArgsConstructor;


import lombok.extern.slf4j.Slf4j;
import org.com.camerquiz.dto.request.UserRequestDTO;


import org.com.camerquiz.dto.response.UserGainResponseDTO;


import org.com.camerquiz.dto.response.UserResponseDTO;


import org.com.camerquiz.dto.response.UserPartyResponseDTO;


import org.com.camerquiz.services.Interfaces.UserServiceInt;


import org.springframework.http.HttpStatus;


import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;


@Slf4j
@RestController
@RequestMapping({"/api/users", "/api/v1/users"})
@RequiredArgsConstructor
public class UserController {

    private final UserServiceInt userService;



    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser

            (@Valid @RequestBody UserRequestDTO userRequestDTO) {

        return ResponseEntity.

                status(HttpStatus.CREATED).

                body(userService.createdUser(userRequestDTO));



    }


    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> rechercherToutUtilisateur(){

        return  ResponseEntity.ok(userService.findAllUsers());
    }


    @PutMapping("/{idUser}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable String idUser,

                                                       @Valid @RequestBody UserRequestDTO userRequestDTO) {



            return ResponseEntity.ok(userService.updatedUser(idUser, userRequestDTO));




    }



    @GetMapping("/{idUser}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable String idUser) {

        return ResponseEntity.ok(userService.findUserById(idUser));

    }




//    @GetMapping("/search")
//    public ResponseEntity<UserResponseDTO> searchUsers(@RequestParam String token) {
//
//        return ResponseEntity.ok(userService.findAllUserByToken(token));
//
//    }





    @DeleteMapping("/{idUser}")
    @PreAuthorize("hasAuthority('user:delete')")
    public ResponseEntity<Void> deleteUser(@PathVariable String idUser) {
        userService.deleteUserById(idUser);
        return ResponseEntity.noContent().build();
    }



    @GetMapping("/{idUser}/score")
    public ResponseEntity<Integer> getScore(@PathVariable String idUser) {

        return ResponseEntity.ok(userService.calculScore(idUser));

    }



    @GetMapping("/{idUser}/gains")
    public ResponseEntity<List<UserGainResponseDTO>> getGainHistory(@PathVariable String idUser) {

        return ResponseEntity.ok(userService.getGainHistory(idUser));

    }



    @GetMapping("/{idUser}/parties")
    public ResponseEntity<List<UserPartyResponseDTO>> getAllParties(@PathVariable String idUser) {

        return ResponseEntity.ok(userService.getAllparty(idUser));

    }
}
