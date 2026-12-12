package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.LoginRequestDTO;
import org.com.camerquiz.dto.request.UserRequestDTO;
import org.com.camerquiz.dto.response.AuthResponseDTO;

public interface AuthServiceInt {

    AuthResponseDTO login(LoginRequestDTO dto);

    AuthResponseDTO register(UserRequestDTO dto);

}
