package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.IdUserPart;
import org.com.camerquiz.entities.UserParty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserPartyRepository extends JpaRepository<UserParty, IdUserPart> {

    @Query("SELECT up FROM UserParty up WHERE up.idUserPart.idUser = :idUser")
    List<UserParty> findUserPartiesByIdUser(@Param("idUser") String idUser);

    @Query("SELECT CASE WHEN COUNT(up) > 0 THEN true ELSE false END FROM UserParty up WHERE up.idUserPart.idUser = :idUser")
    boolean existsByIdUser(@Param("idUser") String idUser);

    @Query("SELECT up FROM UserParty up WHERE up.idUserPart.codePart = :codeParty "
            + "OR (up.part IS NOT NULL AND up.part.codeParty = :codeParty)")
    List<UserParty> findUserPartiesByCodeParty(@Param("codeParty") String codeParty);
}
