package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.Difficulty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DifficultyRepository extends JpaRepository<Difficulty, Long> {

    List<Difficulty> findAllByLabelDifficultyContainingIgnoreCase(String idDifficulty);



    Optional<Difficulty> findByLabelDifficultyIgnoreCase(String LabelDifficulty);


    boolean existsByLabelDifficultyIgnoreCase(String labelDifficulty);

    boolean existsByLabelDifficultyIgnoreCaseAndIdDifficultyNot(String labelDifficulty, long idDifficulty);
}
