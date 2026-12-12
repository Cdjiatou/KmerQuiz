package org.com.camerquiz.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.LoginRequestDTO;
import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.services.Interfaces.UserServiceInt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping({"/api/auth", "/api/v1/auth"})
@RequiredArgsConstructor
public class AuthController {

    private final UserServiceInt userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO created = userService.createdUser(request);
        String token = jwtService.generateToken(created.pseudo());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", token,
                "tokenType", "Bearer",
                "user", created
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.pseudo(), request.password())
        );
        String token = jwtService.generateToken(request.pseudo());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "tokenType", "Bearer"
        ));
    }
}
