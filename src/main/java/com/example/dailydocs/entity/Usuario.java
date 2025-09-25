package com.example.dailydocs.entity;

import java.util.List;

import com.example.dailydocs.util.Rol;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Entity
@Data
public class Usuario {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombres;

    private String apellidos;
    
    @Column(nullable = false,unique = true)
    private String correo;

    private String contraseña;

    //Guardar en base de datos un rol
    @Enumerated(EnumType.STRING)
    private Rol role;

    @OneToMany(mappedBy = "usuario")
    @JsonIgnore 
    private List<Documento> documents;

}
