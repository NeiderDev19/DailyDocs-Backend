package com.example.dailydocs.config.app;

import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.example.dailydocs.config.security.CustomUserDetailsService;
import com.example.dailydocs.config.security.JwtTokenProvider;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class StompChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider jwtService; // tu servicio para validar token
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                System.out.println("token " + token);
                String username = jwtService.obtenerUsernameDelJWT(token);
                if (username != null && jwtService.validarToken(token)) {
                    // Obtener los roles del token
                    Claims claims = Jwts.parserBuilder()
                            .setSigningKey(jwtService.getJwtSecret())
                            .build()
                            .parseClaimsJws(token)
                            .getBody();

                    // Obtener el documento desde el token

                    String rol = claims.get("rol", String.class);
                    String permisos = claims.get("permisos", String.class); // Recuperar los permisos

                    // Convertir roles en GrantedAuthority
                    // Convertimos el rol a Authority
                    List<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority(rol));

                    if (permisos != null && !permisos.isEmpty()) {
                        Arrays.stream(permisos.split(","))
                                .map(String::trim)
                                .map(SimpleGrantedAuthority::new)
                                .forEach(authorities::add);
                    }
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, authorities);
                    accessor.setUser(authentication);
                     //SecurityContextHolder.getContext().setAuthentication(authentication); // 🔑 asocia el user a la sesión STOMP
                }
            } else {
                throw new IllegalArgumentException("Token no válido o vacío Interceptor");
            }
        }
        return message;
    }
}