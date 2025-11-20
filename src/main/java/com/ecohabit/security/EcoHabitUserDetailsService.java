package com.ecohabit.security;

import com.ecohabit.entity.User;
import com.ecohabit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

@Service
public class EcoHabitUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    	System.out.println("=== Buscando usuario: " + username);
        Optional<User> userOptional = userRepository.findByEmail(username);
        if (userOptional.isEmpty()) {
            userOptional = userRepository.findByUsername(username);
        }
        User user = userOptional.orElseThrow(() -> 
            new UsernameNotFoundException("No se encontró usuario con: " + username)
        );
        
        System.out.println("=== Usuario encontrado: " + user.getUsername());
        System.out.println("=== Rol del usuario: " + user.getRole());
        System.out.println("=== Usuario activo: " + user.isActive());
        
        Collection<GrantedAuthority> authorities = Collections.singleton(
            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isActive(),
                true,
                true,
                true,
                authorities);
    }
}