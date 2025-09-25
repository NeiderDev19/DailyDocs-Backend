package com.example.dailydocs.controller;

import java.io.IOException;
import java.util.List;

import org.apache.http.HttpStatus;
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
import org.springframework.web.multipart.MultipartFile;

import com.example.dailydocs.entity.Documento;
import com.example.dailydocs.service.DocumentoService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoController {

    @Autowired
    DocumentoService documentoService;

    @GetMapping
    public List<Documento> getDocumentos(){
        return documentoService.listarDocumentos();
    }

    @GetMapping("/{id}")
    public Documento getDocumentosByID(@PathVariable Long id){
        return documentoService.getDocumentoByID(id);
    }

    @GetMapping("/usuario/{id}")
    public List<Documento> getDocumentosUsuarioById(@PathVariable Integer id){
        return documentoService.getDocumentosByIdUsuario(id);
    }

    @PostMapping("/save")
    public Documento subirDocumento(@RequestPart("doc") String doc,@RequestParam("idUser") Integer idUser,@RequestPart(name = "file" , required = false) MultipartFile file)throws IOException, JsonProcessingException {
        // Convertir el JSON a objeto Documento
        ObjectMapper mapper = new ObjectMapper();
        Documento document = mapper.readValue(doc, Documento.class);
        return documentoService.guardarDocumento(document, idUser, file);
    }

    @DeleteMapping("/delete/{id}")
    public void borrarDocumento(@PathVariable Long id){
        documentoService.eliminarDocumento(id);
    }

    @PutMapping
    public ResponseEntity<Documento> editarDocumento(@RequestParam Long id,@RequestPart("doc") Documento documento,@RequestPart(name = "file", required = false) MultipartFile file){
        try {
             return ResponseEntity.ok(documentoService.editarDocumento(id, documento, file));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
        }
    }
    
}
