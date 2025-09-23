package com.example.dailydocs.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Token {
    
    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

     @Column(name = "codigo",nullable = false)
    private int codigo;

    @Column(name = "token_expiration")
    private LocalDateTime tokenExpiration;
    
    @Column(name = "correo")
    private String correo;

    @Column(nullable = false)
    private boolean verificado = false; 

}
