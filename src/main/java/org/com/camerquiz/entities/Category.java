package org.com.camerquiz.entities;


import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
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
