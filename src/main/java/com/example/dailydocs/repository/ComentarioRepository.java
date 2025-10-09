package com.example.dailydocs.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.dailydocs.entity.Comentario;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario,Long>{

    List<Comentario> findByDocumentoId(Long id);
    
}
