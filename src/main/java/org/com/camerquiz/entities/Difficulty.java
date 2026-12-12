package org.com.camerquiz.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Difficulty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long idDifficulty;

    @Basic(optional = true)
    private String labelDifficulty;

    @OneToMany(mappedBy = "difficulty", cascade = CascadeType.ALL)
    private List<Question> questions;


}
