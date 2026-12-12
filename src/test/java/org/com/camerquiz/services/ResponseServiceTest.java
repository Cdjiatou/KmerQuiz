package org.com.camerquiz.services;

import org.com.camerquiz.dto.request.ResponseRequestDTO;
import org.com.camerquiz.dto.response.ResponseResponseDTO;
import org.com.camerquiz.entities.Question;
import org.com.camerquiz.entities.Response;
import org.com.camerquiz.mappers.ResponseMapper;
import org.com.camerquiz.repositories.QuestionParty;
import org.com.camerquiz.repositories.ResponseRepository;
import org.com.camerquiz.services.Implementation.ResponseService;
import org.com.camerquiz.services.exception.RessourceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResponseServiceTest {

    @Mock
    ResponseRepository responseRepository;
    @Mock
    ResponseMapper responseMapper;
    @Mock
    QuestionParty questionRepository;

    @InjectMocks
    ResponseService responseService;

    @Test
    @DisplayName("createResponse, getResponseById, updateResponse, findAll")
    void crudOperations_shouldWork() {
        Question q = new Question();
        q.setIdQuestion(1L);
        Response r = new Response();
        r.setIdResponse(10L);
        r.setQuestion(q);
        ResponseRequestDTO req = new ResponseRequestDTO("Yaoundé", 1L);
        ResponseResponseDTO dto = new ResponseResponseDTO(10L, "Yaoundé", true, true, 1L);

        when(questionRepository.findById(1L)).thenReturn(Optional.of(q));
        when(responseMapper.toEntity(req)).thenReturn(r);
        when(responseRepository.save(r)).thenReturn(r);
        when(responseMapper.toDTO(r)).thenReturn(dto);
        assertThat(responseService.createResponse(req)).isEqualTo(dto);

        when(responseRepository.findById(10L)).thenReturn(Optional.of(r));
        assertThat(responseService.getResponseById(10L)).isEqualTo(dto);
        assertThat(responseService.updateResponse(10L, req)).isEqualTo(dto);

        when(responseRepository.findAll()).thenReturn(List.of(r));
        when(responseMapper.toDTOList(List.of(r))).thenReturn(List.of(dto));
        assertThat(responseService.findAll()).containsExactly(dto);

        when(responseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> responseService.getResponseById(99L)).isInstanceOf(RessourceException.class);
    }
}
