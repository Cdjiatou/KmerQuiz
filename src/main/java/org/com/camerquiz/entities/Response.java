package org.com.camerquiz.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
