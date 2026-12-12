package org.com.camerquiz.entities;


import jakarta.persistence.Embeddable;
import lombok.Data;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.io.Serializable;

@Embeddable
@Data
public class IdQuizQuestion implements Serializable {

    private static final long serialVersionUID = 1L;

    private long idQuiz;

    private long idQuestion;


}
