package com.example.dailydocs.service.ServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.dailydocs.entity.Documento;
import com.example.dailydocs.entity.Usuario;
import com.example.dailydocs.repository.DocumentoRepository;
import com.example.dailydocs.repository.UsuarioRepository;
import com.example.dailydocs.service.DocumentoService;
import org.springframework.beans.BeanUtils;


@Service
public class DocumentoServiceImpl implements DocumentoService{

    @Autowired
    DocumentoRepository documentoRepository;

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    AwsS3ServiceImpl awsS3ServiceImpl;
    

    @Override
    public Documento guardarDocumento(Documento doc, Integer idUser, MultipartFile file) {
        Documento document = new Documento();
        document.setTitulo(doc.getTitulo());
        document.setContenido(doc.getContenido());
        Usuario user = usuarioRepository.findById(idUser).orElseThrow(()-> new RuntimeException("No se encontro el usuario"));
        document.setUsuario(user);
        document.setCategoria(doc.getCategoria());
        document.setEtiquetas(doc.getEtiquetas());

        if(file != null && !file.isEmpty()){
            String folder = "bitacora" + user.getId();
            String fileUrl = awsS3ServiceImpl.uploadFileCarpeta(file, folder);
            document.setUrlArchivo(fileUrl);
        }

        return documentoRepository.save(document);
    }

    @Override
    public List<Documento> listarDocumentos() {
        return documentoRepository.findAll();
    }

    @Override
    public Documento getDocumentoByID(Long id) {
        return documentoRepository.findById(id).orElseThrow(()->new RuntimeException("no se encontro el documento"));
    }

    @Override
    public void eliminarDocumento(Long id) {
        Documento doc = documentoRepository.findById(id).orElseThrow(()-> new RuntimeException("No se encontro el documento"));
        String oldKey = extractKeyFromUrl(doc.getUrlArchivo());
        awsS3ServiceImpl.deleteObjectFromS3(oldKey);
        documentoRepository.deleteById(id);
    }

    private String extractKeyFromUrl(String url) {
    if (url == null || !url.contains(".com/")) {
        throw new IllegalArgumentException("La URL no es válida: " + url);
    }
    // Obtiene todo lo que va después de ".com/"
    return url.substring(url.indexOf(".com/") + 5);
    }

    @Override
    public List<Documento> getDocumentosByIdUsuario(Integer id) {
        return documentoRepository.findByUsuarioId(id);
    }

    @Override
    @Transactional
    public Documento editarDocumento(Long id, Documento doc, MultipartFile file) {
        Documento document = documentoRepository.findById(id).orElseThrow(()->new RuntimeException("no se encontro un documento con ese id"));

        BeanUtils.copyProperties(doc,document,"id","fechaCreacion","urlArchivo","usuario");

        if(file != null && !file.isEmpty()){
            if(document.getUrlArchivo()!=null){
                //borrar archivo viejo
                String oldKey = extractKeyFromUrl(document.getUrlArchivo());
                awsS3ServiceImpl.deleteObjectFromS3(oldKey);
            }
            //subir nuevo archivo
            String folder = "bitacora" + document.getUsuario().getId();
            String fileUrl = awsS3ServiceImpl.uploadFileCarpeta(file, folder);
            document.setUrlArchivo(fileUrl);
        }

        return documentoRepository.save(document);
        
    }
    
}
