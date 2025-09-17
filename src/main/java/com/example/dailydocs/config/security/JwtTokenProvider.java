package com.example.dailydocs.config.security;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final SecretKey jwtSecret = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    @Value("${app.jwt-expiration-milliseconds}")
	private int jwtExpirationInMs;

	public String generarToken(Authentication authentication) {
	    String correo ;
		 // Caso login normal
		if (authentication.getPrincipal() instanceof UserDetails) {
			correo = authentication.getName();
		}
		// Caso login con Google (OAuth2)
		else if (authentication.getPrincipal() instanceof OAuth2User) {
			OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
			correo = oauthUser.getAttribute("email");
		} else {
			throw new RuntimeException("Tipo de autenticación no soportado");
		}
	    Date fechaActual = new Date();
	    Date fechaExpiracion = new Date(fechaActual.getTime() + jwtExpirationInMs);
	    
	    // Obtener el usuario
	    Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(correo);

         if (!usuarioOpt.isPresent()) {
        throw new UsernameNotFoundException("Usuario no encontrado con correo: " + correo);
        }

        Usuario usuario = usuarioOpt.get(); 
	    
	    Map<String, Object> extra = new HashMap<>();
        extra.put("nombre", usuario.getNombres() + " " + usuario.getApellidos());
        extra.put("correo", usuario.getCorreo());
        // convertir permisos a Strings
		/* extra.put(
    "permisos",
    usuario.getRole()
           .getPermissions()
           .stream()
           .map(Permission::toString) // o un getter como getCode()
           .collect(Collectors.toList())
);
 */

        // Agregar el rol (recordando que solo hay un rol por usuario en tu modelo)
        String rol = "ROLE_" + usuario.getRole().name();
        extra.put("rol", rol);

        extra.put("id", usuario.getId()); // ID del usuario
	    
	    // Generar el token
	    String token = Jwts.builder()
	            .setSubject(correo)
	            .setIssuedAt(fechaActual)
	            .addClaims(extra)  // Incluir los roles en los claims
	            .setExpiration(fechaExpiracion)
	            .signWith(jwtSecret)
	            .compact();
	    
	    return token;
	}

	public String obtenerUsernameDelJWT(String token) {
	    Claims claims = Jwts.parserBuilder()
	        .setSigningKey(jwtSecret) // Usa la misma clave
	        .build()
	        .parseClaimsJws(token)
	        .getBody();
	    return claims.getSubject(); // Devuelve el nombre de usuario
	}

	public boolean validarToken(String token) {
	    try {
	    	Jwts.parserBuilder().setSigningKey(jwtSecret).build().parseClaimsJws(token);
			return true;
	    } catch (JwtException | IllegalArgumentException ex) {
	        return false; // Token inválido o error en la estructura
	    }
	}
	
	public SecretKey getJwtSecret() {
	    return jwtSecret;
	}
    
}
