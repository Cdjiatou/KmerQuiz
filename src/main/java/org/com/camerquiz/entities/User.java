package org.com.camerquiz.entities;

import  java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Data;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;

@Data
@Entity
@Table(name = "users")

public class User {


    @Id
    private String idUser;


    @Basic(optional = false)
    private String pseudo;


    @Basic(optional = false)
    private String password;


    @Basic(optional = false)
    private String emailUser;


    @Basic(optional = false)
    private String phoneUser;

    @Basic(optional = false)
    private  String avatarUser;


    @Basic(optional=false)
    private int globalScore;

    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    UserStatus userStatus;

    @Basic(optional = false)
    private  Date InscriptionDateUser;


    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private UserRole userRole;


    @OneToMany(fetch= FetchType.LAZY, mappedBy = "user", cascade = CascadeType.ALL)
    private List<Quiz> quizzes ;


    @ManyToOne
    @JoinColumn(name = "idGain")
    private Gain gain;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user", cascade = CascadeType.ALL)
    private List<UserParty> userParties;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserGain> userGains = new HashSet<>();



}
