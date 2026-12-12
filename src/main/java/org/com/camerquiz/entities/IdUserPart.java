package org.com.camerquiz.entities;


import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;

@Embeddable
@Data
public class IdUserPart implements Serializable {

    public static final long serialVersionUID = 1L;

    private String idUser;

    private String codePart;
}
