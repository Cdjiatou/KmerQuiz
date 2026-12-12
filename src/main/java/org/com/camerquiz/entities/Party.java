package org.com.camerquiz.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.com.camerquiz.utils.PlayStatus;

import java.util.Date;
import java.util.List;


@Data
@Entity
public class Party {


    @Id
    private String codeParty;


    @Basic(optional = false)
    private Date createdDate;


    @Basic(optional = false)
    private int maxPlayers;


    @Enumerated(EnumType.STRING)
    private PlayStatus playStatus;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "party", cascade = CascadeType.ALL)
    private List<Quiz> quizzes;


}
