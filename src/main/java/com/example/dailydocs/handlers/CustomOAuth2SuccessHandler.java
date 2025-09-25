package com.example.dailydocs.handlers;

import org.springframework.beans.factory.annotation.Autowired;

import com.example.dailydocs.config.security.JwtTokenProvider;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import dto.AuthenticationResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {
   
    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String nombre = oauthUser.getAttribute("name"); // opcional

        Optional<Usuario> usuario = usuarioRepository.findByCorreo(email);

        // Extraer permisos
            List<String> authorities = oauthUser.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

                // Separar roles y permisos
                List<String> permisos = authorities.stream()
                        .filter(auth -> !auth.startsWith("ROLE_"))
                        .collect(Collectors.toList());

        // Generar el JWT
        String token = jwtTokenProvider.generarToken(authentication);

        // redirigir al frontend con el token en la URL
        String redirectUrl = "http://localhost:5173/oauth2/success"
            + "?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
            + "&username=" + URLEncoder.encode(nombre != null ? nombre : email, StandardCharsets.UTF_8)
            + "&id=" + URLEncoder.encode(usuario.get().getId().toString(), StandardCharsets.UTF_8)
            + "&role=" + URLEncoder.encode(usuario.get().getRole().name(), StandardCharsets.UTF_8);


        response.sendRedirect(redirectUrl);

        /* // Construir la respuesta en JSON igual que el login normal
        AuthenticationResponse authResponse = new AuthenticationResponse(
                token,
                nombre != null ? nombre : email,
                authorities, // permisos según como los saques
                usuario.get().getRole(),
                "Login con Google exitoso"
        );

        response.setContentType("application/json");
        new ObjectMapper().writeValue(response.getWriter(), authResponse); */
    }
}
