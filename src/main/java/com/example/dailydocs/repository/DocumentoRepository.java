package com.example.dailydocs.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.dailydocs.entity.Documento;
import java.util.List;


public interface DocumentoRepository extends JpaRepository<Documento,Long> {

    List<Documento> findByUsuarioId(Integer id);

}
