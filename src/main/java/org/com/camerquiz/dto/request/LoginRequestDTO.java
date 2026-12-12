package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "Le pseudo est obligatoire")
        String pseudo,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String password

) {}
