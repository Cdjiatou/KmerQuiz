package org.com.camerquiz.dto.response;

public record CategoryResponseDTO(
        long idCategory,
        String labelCategory,
        String description
) {
}
