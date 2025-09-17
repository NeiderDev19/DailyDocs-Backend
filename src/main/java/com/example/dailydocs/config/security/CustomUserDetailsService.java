package com.example.dailydocs.config.security;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService{

    @Autowired
    UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario user = usuarioRepository.findByCorreo(correo).orElseThrow(()-> new UsernameNotFoundException("Usuario no encontrado con este documento"));
        
        Set<GrantedAuthority> authorities = new HashSet<>();

        user.getRole().getPermissions().forEach(permissions -> authorities.add(new SimpleGrantedAuthority(permissions.name())));

        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        return new org.springframework.security.core.userdetails.User(
            user.getCorreo(),
            user.getContraseña(),
            authorities
        );
    }

    
}
