package org.com.camerquiz.controllers;

import org.com.camerquiz.security.JwtService;
import org.com.camerquiz.security.SecurityConfig;
import org.com.camerquiz.security.UserPrincipalService;
import org.com.camerquiz.services.Interfaces.UserServiceInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserServiceInt userService;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    AuthenticationManager authenticationManager;
    @MockitoBean
    UserPrincipalService userPrincipalService;

    @Test
    @DisplayName("POST /api/v1/auth/login : connexion réussie (200, tokenType=Bearer)")
    void login_shouldReturn200_withBearerToken() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("alice237", null));
        when(jwtService.generateToken("alice237")).thenReturn("fake.jwt.token");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pseudo\":\"alice237\",\"password\":\"Secret#2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").value("fake.jwt.token"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login : mauvais mot de passe retourne 401")
    void login_shouldReturn401_whenBadCredentials() throws Exception {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pseudo\":\"alice237\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login : corps vide ou invalide retourne 400")
    void login_shouldReturn400_whenBodyEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.pseudo").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }
}
