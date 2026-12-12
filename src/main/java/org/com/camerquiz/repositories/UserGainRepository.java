package org.com.camerquiz.repositories;

import org.com.camerquiz.entities.IduserGain;
import org.com.camerquiz.entities.UserGain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserGainRepository extends JpaRepository<UserGain, IduserGain> {

    @Query("SELECT CASE WHEN COUNT(ug) > 0 THEN true ELSE false END FROM UserGain ug WHERE ug.iduserGain.idUser = :idUser")
    boolean existsByIdUser(@Param("idUser") String idUser);

    @Query("SELECT ug FROM UserGain ug WHERE ug.iduserGain.idUser = :idUser")
    List<UserGain> findUserGainByIdUser(@Param("idUser") String idUser);
}
