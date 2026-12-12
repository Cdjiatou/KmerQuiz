package org.com.camerquiz.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;

public record UserRequestDTO(


        
        @NotBlank
        @Email
        String emailUser,



        @NotBlank
        @Size(min = 9, max = 12)
        String phoneUser,



        @NotBlank
        @Size(min = 8, max = 10)
        String pseudo,



        @NotBlank
        @Size(min = 8)
        String password,



        @NotBlank
        String avatarUser,



        UserRole userRole,


        UserStatus userStatus


) {
}
