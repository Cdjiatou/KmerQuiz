package org.com.camerquiz.security;

import lombok.Getter;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.utils.UserRole;
import org.com.camerquiz.utils.UserStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {



    private final String idUser;



    private final String pseudo;



    private final String password;



    private final UserRole userRole;


    private final UserStatus userStatus;


    private final List<SimpleGrantedAuthority> authorities;


    public UserPrincipal(User user) {

        this.idUser = user.getIdUser();


        this.pseudo = user.getPseudo();


        this.password = user.getPassword();


        this.userRole = user.getUserRole();


        this.userStatus = user.getUserStatus();


        this.authorities = (userRole != null) ? userRole.getAuthorities() : List.of();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }



    @Override
    public String getPassword() {
        return password;
    }


    @Override
    public String getUsername() {
        return pseudo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }



    @Override
    public boolean isAccountNonLocked() {
        return userStatus != UserStatus.SUSPEND;
    }



    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }



    @Override
    public boolean isEnabled() {
        return userStatus == UserStatus.ACTIVE;
    }
}
