package org.com.camerquiz.entities;


import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Response {

    @Id
    private long idResponse;

    private String labelReponse;

    private boolean labelresponse;

    private boolean isCorrect;

   @ManyToOne
    @JoinColumn(referencedColumnName = "idQuestion")
     private Question question;





}
