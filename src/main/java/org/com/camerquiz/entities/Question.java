package org.com.camerquiz.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity

public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(unique = true)
    private long idQuestion;


    @Basic(optional = false)
    private String questionText1;

    private String questionText2;

    private String questionText3;

    @Basic(optional= true)
    private int durationQuestion;


    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private List<QuizQuestion> quizQuestions;

    @ManyToOne
    @JoinColumn(name = "idDifficulty", referencedColumnName = "idDifficulty")
    private Difficulty difficulty;

    @ManyToMany

    @JoinTable(
            name = "question_category",
            joinColumns = @JoinColumn(name = "idQuestion"),
            inverseJoinColumns = @JoinColumn(name = "idCategory")
    )
    private List<Category> categories;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "question", cascade = CascadeType.ALL)
    private List<Response> responses;


    @OneToMany(mappedBy = "question", cascade =CascadeType.ALL)
    private List<Ressource> ressources;
}
