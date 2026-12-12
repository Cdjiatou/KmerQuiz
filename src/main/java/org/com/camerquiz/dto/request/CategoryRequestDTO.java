package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequestDTO(
        @NotBlank
        String labelCategory,
        String description
) {
}
