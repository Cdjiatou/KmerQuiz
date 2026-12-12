package org.com.camerquiz.dto.response;

public record AuthResponseDTO(

        String token,

       String tokenType,

        UserResponseDTO user


) {}
