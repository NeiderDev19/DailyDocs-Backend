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
import org.springframework.web.bind.annotation.RestController;

import com.example.dailydocs.config.security.JwtTokenProvider;
import com.example.dailydocs.service.AuthService;

import dto.AuthenticationRequest;
import dto.AuthenticationResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("api/authenticate")
public class AuthController {


@Autowired
AuthService authService;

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

    



    
}
