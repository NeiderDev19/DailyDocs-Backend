package com.example.dailydocs.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.example.dailydocs.entity.Documento;

public interface DocumentoService {

    Documento guardarDocumento(Documento doc,Integer idUser,MultipartFile file);
    List<Documento> listarDocumentos();
    Documento getDocumentoByID(Long id);
    List<Documento> getDocumentosByIdUsuario(Integer id);
    void eliminarDocumento(Long id);
    Documento editarDocumento(Long id,Documento doc,MultipartFile file);
}
