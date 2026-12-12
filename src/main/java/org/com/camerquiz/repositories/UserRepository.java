package org.com.camerquiz.repositories;


import org.com.camerquiz.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {


   Optional<User> findUserByPseudo(String pseudo);


    List<User> findAllByPseudoContainingIgnoreCaseOrEmailUserContainingIgnoreCase(String pseudo, String email);


    List<User> findAllByPseudoAndEmailUser(String pseudo, String emailUser);

    @NativeQuery(value = "SELECT * FROM users WHERE avatar_user is null")

    User getAllUserWithAvatar();



    @Modifying
    @Query(value = "DELETE FROM User u WHERE u.pseudo = :pseudo and u.idUser = :id")
    void deleteByPseudoAndIdUser(@Param("pseudo") String pseudo, @Param("id") String idUser);


    boolean existsByPseudo(String pseudo);



    boolean existsByEmailUser(String email);

}
