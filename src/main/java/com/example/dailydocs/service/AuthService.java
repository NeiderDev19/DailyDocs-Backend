package com.example.dailydocs.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.dailydocs.config.security.JwtTokenProvider;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;
import com.example.dailydocs.util.Rol;

import dto.AuthenticationRequest;
import dto.AuthenticationResponse;

@Service
public class AuthService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

     public AuthenticationResponse login(AuthenticationRequest authRequest) {
        try {
            Optional<Usuario> usuario = usuarioRepository.findByCorreo(authRequest.getCorreo());
            // 1. Autenticar usuario
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                           authRequest.getCorreo(),
                           authRequest.getPassword()
                    )
            );

            // 2. Colocar autenticación en el contexto
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 3. Generar token
            String token = jwtTokenProvider.generarToken(authentication);

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            
             // Extraer permisos
            List<String> authorities = userDetails.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

                // Separar roles y permisos
                List<String> permisos = authorities.stream()
                        .filter(auth -> !auth.startsWith("ROLE_"))
                        .collect(Collectors.toList());
                
                Rol role = usuario.get().getRole();


              
  
            return new AuthenticationResponse
            (token, 
            usuario.get().getNombres() + " " + usuario.get().getApellidos() ,
            permisos,
            role,
            "Login Exitoso",
            usuario.get().getId());
        } catch (BadCredentialsException ex) {
            return new AuthenticationResponse(
                    null,
                    null,
                    List.of(),
                    null,
                    "Credenciales invalidas " + usuarioRepository.findByCorreo(authRequest.getCorreo()),
                    null
            );
        }
    }

    public void recodificarContraseñas(){
        List<Usuario> usuarios = usuarioRepository.findAll();
        for(Usuario usuario:usuarios){
        if (!usuario.getContraseña().startsWith("$2a$")) { // Si no es una contraseña codificada con BCrypt
	                usuario.setContraseña(passwordEncoder.encode(usuario.getContraseña()));
	                usuarioRepository.save(usuario);
	            }
        }
    }
    
}
