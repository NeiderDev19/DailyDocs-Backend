package com.example.dailydocs.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String contenido; // notas o texto de la bitácora

    @ManyToOne
    @JoinColumn(name = "id_user")
    private Usuario usuario;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    private String categoria;

     @ElementCollection
    private List<String> etiquetas; // tags tipo "spring", "jwt", "docker"

    private String nombreArchivo;   // si sube archivo
    private String urlArchivo;      // ruta donde se guarda el archivo

    @OneToMany(mappedBy = "documento")
    @JsonIgnore
    private List<Comentario> comentarios;
    
}
