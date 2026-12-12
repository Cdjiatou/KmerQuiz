package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.QuestionRequestDTO;


import org.com.camerquiz.dto.response.QuestionResponseDTO;


import org.com.camerquiz.dto.response.ResponseResponseDTO;


import org.com.camerquiz.dto.response.RessourceResponseDTO;


import java.util.List;

public interface QuestionServiceInt {



    QuestionResponseDTO createQuestion(QuestionRequestDTO questionRequestDTO);



    QuestionResponseDTO getQuestionById(long idQuestion);




    QuestionResponseDTO updateQuestion(long idQuestion, QuestionRequestDTO questionRequestDTO);




    List<QuestionResponseDTO> findAll();



    void deleteQuestion(long idQuestion);



    List<ResponseResponseDTO> getResponses(long idQuestion);



    List<RessourceResponseDTO> getRessources(long idQuestion);


    List<String> getAllLabelQuestion(long idQuestion);
}
