package org.com.camerquiz.services.Implementation;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.LoginRequestDTO;
import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.AuthResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.services.Interfaces.AuthServiceInt;
import org.com.camerquiz.services.Interfaces.UserServiceInt;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthServiceInt {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final UserServiceInt userService;






    @Override
    public AuthResponseDTO login(LoginRequestDTO dto) {


        Authentication authentication = authenticationManager.authenticate(

                new UsernamePasswordAuthenticationToken(dto.pseudo(), dto.password())
        );


        String token = jwtService.generateToken(authentication.getName());


        String role = authentication.getAuthorities()

                .stream()

                .map(a -> a.getAuthority())

                .filter(a -> a.startsWith("ROLE_"))

                .map(a -> a.replace("ROLE_", ""))

                .findFirst()

                .orElse("PLAYER");

        UserResponseDTO user = userService.findByPseudo(authentication.getName());


        return new AuthResponseDTO(token, "Bearer",user);
    }




    @Override
    public AuthResponseDTO register(UserRequestDTO dto) {


        UserResponseDTO created = userService.createdUser(dto);


        String token = jwtService.generateToken(created.pseudo());

        String role = (created.userRole() != null) ? created.userRole().name() : "PLAYER";

        return new AuthResponseDTO(token, "Bearer", created);
    }

}
