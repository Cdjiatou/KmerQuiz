package org.com.camerquiz.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data

public class QuizQuestion {

    @EmbeddedId

    private IdQuizQuestion idQuizQuestion;

    @Basic(optional = false)
    private Boolean status;

    @ManyToOne
    @JoinColumn(name = "idQuestion", referencedColumnName = "idQuestion", insertable = false, updatable = false)

    private Question question;


    @ManyToOne
    @JoinColumn(name = "idQuiz", referencedColumnName = "idQuiz", insertable = false, updatable = false)
    private Quiz quiz;


}
