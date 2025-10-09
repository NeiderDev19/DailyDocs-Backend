package com.example.dailydocs.config.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.dailydocs.entity.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Autowired
    CustomUserDetailsService userDetailsService;

	// ❌ No filtrar el handshake de WebSocket
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return path.startsWith("/ws"); // ignora todo lo que pase por /ws/**
    }


    //Bearer token de acceso
	private String obtenerJWTdeLaSolicitud(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		if(StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer")) {
			return bearerToken.substring(7);
		}
		return null;
	}


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        //obtenemos el token de la solicitud
        String token = obtenerJWTdeLaSolicitud(request);
    
         // Validamos el token
	    if (StringUtils.hasText(token) && jwtTokenProvider.validarToken(token)) {  
	        // Obtenemos el username del token
	        String username = jwtTokenProvider.obtenerUsernameDelJWT(token);
	        // Obtener los roles del token
	        Claims claims = Jwts.parserBuilder()
	                .setSigningKey(jwtTokenProvider.getJwtSecret())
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


	        // Cargar usuario con roles
            //UserDetails userDetails = new User(username, "", authorities);

	        // Cargamos el usuario asociado al token
	        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
	        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
	        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
	        
	        // Establecemos la seguridad
	        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
	    } else {
	        System.out.println("Token no válido o vacío");
	    }
	    filterChain.doFilter(request, response);
    }
    
}
