package org.com.camerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import lombok.Data;



@Entity
@Data

public class UserParty {

    @EmbeddedId

    private IdUserPart idUserPart;


    @Basic(optional = false)
    private double scorePlayer;

    @ManyToOne
    @JoinColumn(name = "idUser",referencedColumnName = "idUser", insertable = false, updatable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "codeParty", referencedColumnName = "codeParty")
    private Party part;


}
