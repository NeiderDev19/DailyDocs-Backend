package com.example.dailydocs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import com.example.dailydocs.entity.Comentario;
import com.example.dailydocs.service.ComentarioService;

@RestController
@RequestMapping("/api/comentarios")
public class ComentarioController {

    @Autowired
    ComentarioService comentarioService;

    @GetMapping("/{id}")
    public List<Comentario> getComentariosByDocumento(@PathVariable Long id){
        return comentarioService.getComentariosDocumento(id);
    }

    @PostMapping("/document/{id}")
    public Comentario addComentarioDocumento(@PathVariable Long id,@RequestBody Comentario comentario,@RequestParam Integer idUsuario){
        return comentarioService.anadirComentarioDocumento(id, comentario, idUsuario);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteComentario(@PathVariable Long id){
        comentarioService.deleteComentario(id);
        return ResponseEntity.noContent().build(); //204 no content
    }

    @PutMapping("/{id}")
    public Comentario editarComentario(@PathVariable Long id , @RequestPart String texto){
        return comentarioService.editComentario(id, texto);
    }

    
}
