package com.example.dailydocs.service.ServiceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.UsuarioRepository;
import com.example.dailydocs.service.UsuarioService;
import com.example.dailydocs.util.Rol;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public Usuario registerUsuario(Usuario usuario) {
        //validar si ya existe un usuario con el correo
        if(usuarioRepository.findByCorreo(usuario.getCorreo()).isPresent()){
            throw new RuntimeException("El usuario ya esta registrado");
        }

        //codificar la contraseña
        String contraseña = passwordEncoder.encode(usuario.getContraseña());

        usuario.setContraseña(contraseña);

        usuario.setRole(Rol.USER);

        return usuarioRepository.save(usuario);
        
    }

    @Override
    public List<Usuario> getUser() {
        return usuarioRepository.findAll();
    }

    @Override
    public Usuario getUsuarioById(Integer id) {
        return usuarioRepository.findById(id).orElseThrow(() -> 
        new RuntimeException("no se encontro el usuario"));
    }
    
}
