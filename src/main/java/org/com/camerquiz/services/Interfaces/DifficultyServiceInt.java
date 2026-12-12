package org.com.camerquiz.services.Interfaces;

import org.com.camerquiz.dto.request.DifficultyRequestDTO;


import org.com.camerquiz.dto.response.QuestionResponseDTO;


import java.util.List;



public interface DifficultyServiceInt {


    DifficultyRequestDTO save(DifficultyRequestDTO difficultyRequestDTO);


    DifficultyRequestDTO getDifficultyById(long idDifficulty);



    DifficultyRequestDTO update     (DifficultyRequestDTO difficultyRequestDTO);



    List<DifficultyRequestDTO> getByLabelDifficulty(String labelDifficulty);


    void deleteByLabelDifficulty(String labelDifficulty);



    void deleteDifficulty(long idDifficulty);



    List <QuestionResponseDTO> findAllQuestion(long idQuestion);

}
