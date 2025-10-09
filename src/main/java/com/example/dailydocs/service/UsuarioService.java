package com.example.dailydocs.service;

import java.util.List;

import com.example.dailydocs.entity.Usuario;

public interface UsuarioService {

    Usuario registerUsuario(Usuario usuario);
    List<Usuario> getUser();
    Usuario getUsuarioById(Integer id);
    
}
