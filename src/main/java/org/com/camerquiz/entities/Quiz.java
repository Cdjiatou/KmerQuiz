package org.com.camerquiz.entities;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import lombok.Data;
import org.com.camerquiz.utils.PlayStatus;

import java.util.Date;
import java.util.List;


@Data
@Entity

public class Quiz {


    @Id
    @Column(unique = true)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long idQuiz;


    @Basic(optional = false)
    private String titleQuiz;


    private String descriptionQuiz;

    @Basic(optional = false)
    private Date beginDateQuiz;


    @Basic(optional = false)
    private Date endDateQuiz;


    @Basic(optional = false)
    private double totalScoreQuiz;

    @Basic(optional = false)
    private double minScoreSquiz;

    @Basic(optional = false)
    private  int DurationGame;

    @Basic(optional = false)
    private int nberOfQuestionQuiz;

    @Basic(optional = false)
    @Enumerated(EnumType.STRING)
    private PlayStatus quizStatus;

    private boolean isValidatedQuiz;


    @ManyToOne
    @JoinColumn(name = "idUser")
    private User user;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL)
    private List<QuizQuestion> quizQuestions;


    @ManyToOne
    @JoinColumn(name="codeParty", referencedColumnName = "codeParty")
    private Party party;

}
