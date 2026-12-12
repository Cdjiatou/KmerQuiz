package org.com.camerquiz.entities;


import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Category {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private long idCategory;

    @Basic(optional = false)
    private String labelCategory;
    private String description;


    @ManyToMany(mappedBy = "categories")
    private List <Question> questions;
}
