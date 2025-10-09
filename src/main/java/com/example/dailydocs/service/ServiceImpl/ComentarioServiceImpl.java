package com.example.dailydocs.service.ServiceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dailydocs.entity.Comentario;
import com.example.dailydocs.entity.Documento;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.ComentarioRepository;
import com.example.dailydocs.repository.DocumentoRepository;
import com.example.dailydocs.repository.UsuarioRepository;
import com.example.dailydocs.service.ComentarioService;

@Service
public class ComentarioServiceImpl implements ComentarioService {

    @Autowired
    ComentarioRepository comentarioRepository;

    @Autowired
    DocumentoRepository documentoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Override
    public List<Comentario> getComentariosDocumento(Long id) {
        return comentarioRepository.findByDocumentoId(id);
    }

    @Override
    public Comentario anadirComentarioDocumento(Long id,Comentario comentario,Integer idUsuario) {
        Documento documento = documentoRepository.findById(id).orElseThrow(() -> new RuntimeException("No se encontro el documento"));
        Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow(() -> new RuntimeException("No se encontro el usuario"));
        comentario.setDocumento(documento);
        comentario.setUsuario(usuario);
        comentario.setTimestamp(System.currentTimeMillis());
        return comentarioRepository.save(comentario);

    }

    @Override
    public void deleteComentario(Long id) {
        comentarioRepository.deleteById(id);
    }

    @Override
    public Comentario editComentario(Long id,String texto) {
        Comentario comentario = comentarioRepository.findById(id).orElseThrow(() -> new RuntimeException("No se encontro el comentario"));
        comentario.setContent(texto);
        comentario.setTimestamp(System.currentTimeMillis());
        return comentarioRepository.save(comentario);
    }
    
}
