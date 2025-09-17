package com.example.dailydocs.config.security;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;


import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;
import com.example.dailydocs.util.Rol;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User oAuth2User = super.loadUser(userRequest);

    // Extraer datos del perfil
    String email = oAuth2User.getAttribute("email");
    String nombre = oAuth2User.getAttribute("given_name");
    String apellido = oAuth2User.getAttribute("family_name");

    // Buscar usuario en DB
    Usuario usuario = usuarioRepository.findByCorreo(email)
            .orElseGet(() -> {
                // Si no existe, registrarlo
                Usuario nuevo = new Usuario();
                nuevo.setCorreo(email);
                nuevo.setNombres(nombre);
                nuevo.setApellidos(apellido);
                nuevo.setContraseña("OAUTH2_USER"); // dummy, no se usa
                nuevo.setRole(Rol.USER); // asignar un rol por defecto
                return usuarioRepository.save(nuevo);
            });

                            // Construir authorities con permisos + rol
                    Set<GrantedAuthority> authorities = new HashSet<>();

                    // Agregar permisos del rol
                    usuario.getRole().getPermissions().forEach(permiso ->
                            authorities.add(new SimpleGrantedAuthority(permiso.name()))
                    );

                    // Agregar el rol
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRole().name()));

    // Retornar usuario con authorities
    return new DefaultOAuth2User(
            authorities,
            oAuth2User.getAttributes(),
            "email" // atributo usado como username
    );
  }
}
