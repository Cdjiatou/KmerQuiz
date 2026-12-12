package org.com.camerquiz.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.com.camerquiz.utils.TypeRessource;

@Entity
@Data
public class Ressource {


    @Id
    private long idRessource;

    @Basic(optional = false)
    private String nomRessource;

    @Basic(optional = false)
    private String descriptionRessource;

    @Basic(optional = false)
    private String urlRessource;


    @Enumerated(EnumType.STRING)
    private TypeRessource typeRessource;


    @ManyToOne
    @JoinColumn(name = "idQuestion", referencedColumnName = "idQuestion")
    private Question question;

    @ManyToOne
    @JoinColumn(name = "idGain", referencedColumnName = "idGain")
    private Gain gain;
}
