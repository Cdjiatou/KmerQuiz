package org.com.camerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
