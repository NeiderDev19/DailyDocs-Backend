package com.example.dailydocs.service;

import java.util.List;

import com.example.dailydocs.entity.Comentario;

public interface ComentarioService {

    List<Comentario> getComentariosDocumento(Long id);
    Comentario anadirComentarioDocumento(Long id,Comentario comentario,Integer idUsuario);
    void deleteComentario(Long id);
    Comentario editComentario(Long id,String texto);

}
