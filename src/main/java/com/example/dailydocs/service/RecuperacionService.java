package com.example.dailydocs.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dailydocs.entity.Token;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.TokenRepository;
import com.example.dailydocs.repository.UsuarioRepository;

@Service
public class RecuperacionService {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    TokenRepository tokenRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    PasswordEncoder passwordEncoder;

    public void eliminarTokensExpirados(String correo){

        List<Token> tokenExpirados = tokenRepository.findByCorreoAndTokenExpirationBefore(correo, LocalDateTime.now());

        if(!tokenExpirados.isEmpty()){
            tokenRepository.deleteAll(tokenExpirados);
        }else{
            System.out.println("No hay tokens expirados");
        }
    }

    public boolean tieneTokenValido(String correo){
        Token tokenValid = tokenRepository.findByCorreoAndTokenExpirationAfter(correo, LocalDateTime.now());
        return tokenValid != null;
    }

    public void enviarCodigoVerificacion(String correo){

    if(tieneTokenValido(correo)){
          throw new RuntimeException("El usuario ya tiene un codigo valido.No se puede generar uno nuevo");
        }

    eliminarTokensExpirados(correo);

    Usuario usuario = usuarioRepository.findByCorreo(correo.toUpperCase()).orElseThrow(()->
    new RuntimeException("El correo no pertenece a un usuario registrado"));
    
    int codigo = generarCodigo(6);
    LocalDateTime expiration = LocalDateTime.now().plusMinutes(15);

    Token token = new Token();
    
    token.setCodigo(codigo);
    token.setTokenExpiration(expiration);
    token.setCorreo(correo);
    tokenRepository.save(token);

    String asunto = "Recuperacion de contraseña";
    String codigoString = String.format("%06d", codigo);

    StringBuilder digitosHtml = new StringBuilder();
        for (char c : codigoString.toCharArray()) {
        digitosHtml.append("<div style='border: 1px solid #ccc; padding: 10px 15px; font-size: 24px; margin: 0 5px; border-radius: 6px; background-color: #f0f0f0;'>")
               .append(c)
               .append("</div>");   
    }



    String cuerpoHtml = "<html>" +
    "<body style='font-family: Arial, sans-serif; background-color: #f9f9f9; padding: 20px;'>" +
        "<div style='max-width: 500px; margin: auto; background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 0 10px rgba(0,0,0,0.1);'>" +

            "<div style='text-align: center; margin-bottom: 20px; '>" +
                "<img src='cid:logoImage' alt='dailydocs Logo' style='width: 120px;'>" +
                "<h2 style='color: #2e6c80; margin-top: 10px;'>Recuperación de contraseña</h2>" +
            "</div>" +

                "<p style='font-size: 16px;'>Tu código de verificación es:</p>" +

                // Aquí cambiamos a columna y centrado
                "<div style='display: flex; flex-direction: column; align-items: center; margin: 20px 0;'>" +
                    digitosHtml.toString() +
                "</div>" +

                "<p style='color: #888; font-size: 14px;'>Este código expirará en 15 minutos.</p>" +
        
            "<hr style='margin-top: 30px;'>" +
            "<p style='font-size: 12px; color: #aaa; text-align: center;'>© 2025 DailyDocs. Todos los derechos reservados.</p>" +
        "</div>" +
    "</body>" +
"</html>";


    emailService.sendHtmlEmail("neidersimarra3@gmail.com", correo, asunto, cuerpoHtml);
    
    }


    public boolean verificarCodigo(String correo,int codigo){
        Token token = tokenRepository.findByCodigoAndCorreo(codigo,correo)
                .orElseThrow(() -> new RuntimeException("token incorrecto o no registrado"));

        if(token.getTokenExpiration().isBefore(LocalDateTime.now())){
            throw new RuntimeException("El token ha expirado");
        }

        token.setVerificado(true);
        tokenRepository.save(token);

        return true;
    }

    @Transactional
    public void cambiarContrasena(String correo,String nuevaContraseña){

        Token token = tokenRepository.findByCorreoAndVerificadoTrue(correo).orElseThrow(()-> new RuntimeException("No hay verificacion para este codigo"));

        Usuario usuario = usuarioRepository.findByCorreo(correo.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Correo no registrado"));

        usuario.setContraseña(passwordEncoder.encode(nuevaContraseña));

        usuarioRepository.save(usuario);


        tokenRepository.deleteByCorreo(correo);
        //borrar el token despues de cambiar la contraseña


    }



    public int generarCodigo(int longitud){
        Random random = new Random();
        int min = (int) Math.pow(10, longitud-1);
        int max = (int) Math.pow(10, longitud) -1;
        return random.nextInt(max - min+ 1) + min;
    }
    
}
