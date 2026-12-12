package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.ResponseRequestDTO;
import org.com.camerquiz.dto.response.ResponseResponseDTO;

import java.util.List;

public interface ResponseServiceInt {


    ResponseResponseDTO createResponse(ResponseRequestDTO responseRequestDTO);


    ResponseResponseDTO getResponseById(long idResponse);


    ResponseResponseDTO updateResponse(long idResponse, ResponseRequestDTO responseRequestDTO);


    List<ResponseResponseDTO> findAll();



    ResponseRequestDTO getByLabelResponse(String labelResponse);



    void deleteResponse(long idResponse);
}
