package org.com.camerquiz.security;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.entities.User;
import org.com.camerquiz.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserPrincipalService implements UserDetailsService {


    private final UserRepository userRepository;

    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {


        User user = userRepository.findUserByPseudo(username).orElseThrow(

                () -> new UsernameNotFoundException("Utilisateur non trouvé avec le pseudo : " + username)
        );


        return new UserPrincipal((User) user);
    }
}
