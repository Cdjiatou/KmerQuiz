package org.com.camerquiz.dto.response;

import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;

import java.util.Date;
import java.util.List;

public record UserResponseDTO(

        String idUser,

        String emailUser,

        String phoneUser,

        String pseudo,

        String avatarUser,

        int globalScore,

        Date inscriptionDateUser,

        UserRole userRole,

        UserStatus userStatus


) {
}
