package org.com.camerquiz.utils;

import lombok.Getter;
import org.com.camerquiz.security.Permission;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Getter
public enum UserRole {

    ADMIN(EnumSet.allOf(Permission.class)),

    PLAYER(EnumSet.of(
            Permission.USER_READ,
            Permission.USER_UPDATE,
            Permission.QUIZ_READ,
            Permission.QUESTION_READ,
            Permission.CATEGORY_READ,
            Permission.DIFFICULTY_READ,
            Permission.RESPONSE_READ,
            Permission.RESSOURCE_READ,
            Permission.PARTY_CREATE,
            Permission.PARTY_READ,
            Permission.PARTY_UPDATE,
            Permission.GAIN_READ
    ));

    private final Set<Permission> permissions;

    UserRole(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public List<SimpleGrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (permissions != null) {
            permissions.forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission.getPermission())));
        }

        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));

        return authorities;
    }
}
