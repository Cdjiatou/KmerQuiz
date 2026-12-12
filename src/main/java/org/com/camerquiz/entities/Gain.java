package org.com.camerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import org.com.camerquiz.utils.TypeGain;


import java.util.List;

@Entity
@Data
@Table(name = "gain")


public class  Gain {

    @Id
    private String idGain;


    @Basic(optional = false)
    private String nomGain;


    @Basic(optional = false)

    @Enumerated(EnumType.STRING)
    private TypeGain typeGain;


    @Basic(optional = false)
    private double scoreMin;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "gain", cascade = CascadeType.ALL)
    private List<User> users;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "gain", cascade = CascadeType.ALL)
    private List<Ressource>ressources;
}
