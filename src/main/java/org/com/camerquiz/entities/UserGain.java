package org.com.camerquiz.entities;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data

public class UserGain {

    @EmbeddedId

    private IduserGain iduserGain;

    @Basic(optional = false)

    private double scoreMin;

    @ManyToOne
    @JoinColumn(name = "idUser", insertable = false, updatable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "GainId", insertable = false, updatable = false)
    private Gain gain;
}
