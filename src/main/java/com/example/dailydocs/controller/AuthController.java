package com.example.dailydocs.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dailydocs.config.security.JwtTokenProvider;
import com.example.dailydocs.service.AuthService;
import com.example.dailydocs.service.RecuperacionService;

import dto.AuthenticationRequest;
import dto.AuthenticationResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/authenticate")
public class AuthController {


@Autowired
AuthService authService;

@Autowired
RecuperacionService recuperacionService;

@Autowired
JwtTokenProvider jwtService;

  @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid AuthenticationRequest authRequest) {
        AuthenticationResponse response = authService.login(authRequest);
        if (response.getToken() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        return ResponseEntity.ok(response);
    }


    @GetMapping("/recodificarContraseñas")
    public ResponseEntity<String> recodificarContraseñas() {
        authService.recodificarContraseñas();
        return ResponseEntity.ok("Contraseñas recodificadas exitosamente");
    }

     @PostMapping("/enviarCodigo")
    public ResponseEntity<String> enviarCodigoRecuperacion(@RequestParam(name = "correo") String correo ){
        try {
            recuperacionService.enviarCodigoVerificacion(correo);
            return ResponseEntity.ok("El codigo de recuperacion fue enviada exitosamente");
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
      
    }


    @PostMapping("/verificarCodigo")
    public ResponseEntity<String> verificarCodigo(@RequestParam String correo, @RequestParam int codigo) {
     try {
        if (recuperacionService.verificarCodigo(correo, codigo)) {
            return ResponseEntity.ok("Código válido. Ahora puedes cambiar tu contraseña.");
        }
        return ResponseEntity.badRequest().body("Código inválido.");
       } catch (Exception ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
       }
    }

    
    @PostMapping("/cambiarContrasena")
    public ResponseEntity<String> cambiarContrasena(@RequestParam String correo, @RequestParam String nuevaContrasena) {
    try {
        recuperacionService.cambiarContrasena(correo, nuevaContrasena);
        return ResponseEntity.ok("Contraseña cambiada exitosamente.");
    } catch (Exception ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
    }





    



    
}
