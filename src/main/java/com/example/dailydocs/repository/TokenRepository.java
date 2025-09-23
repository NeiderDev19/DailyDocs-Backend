package com.example.dailydocs.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.dailydocs.entity.Token;

@Repository
public interface TokenRepository extends JpaRepository<Token,Integer>{

Optional<Token> findByCodigoAndCorreo(int codigo,String correo);

List<Token> findByCorreoAndTokenExpirationBefore(String correo,LocalDateTime hora);

Token findByCorreoAndTokenExpirationAfter(String correo,LocalDateTime hora);

Optional<Token> findByCorreoAndVerificadoTrue(String correo);

void deleteByCorreo(String correo);

}
