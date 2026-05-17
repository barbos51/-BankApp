package org.example.service.impl;

import org.example.exception.UnauthorizedException;
import org.example.models.User;
import org.example.models.UserPrincipal;
import org.example.models.UserRole;
import org.example.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserPrincipalService implements UserDetailsService {

    UserRepository userRepository;
    public UserPrincipalService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

       User user = userRepository.findByEmail(email)
               .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getRole() == UserRole.ROLE_SYSTEM) {
            throw new UnauthorizedException("Access denied");
        }

       return new UserPrincipal(user);


    }
}
