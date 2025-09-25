package dto;

import java.util.List;

import com.example.dailydocs.util.Rol;

import lombok.Data;

@Data
public class AuthenticationResponse {

    private Integer id;
    private String token;
    private String type = "Bearer";  // para indicar el esquema de autorización
    private String username;
    private List<String> permisos;
    private Rol role;
    private String mensaje;

    public AuthenticationResponse(String token, String username, List<String> permisos,Rol role ,String mensaje,Integer id) {
        this.id = id;
        this.token = token;
        this.username = username;
        this.permisos = permisos;
        this.role = role;
        this.mensaje = mensaje;
    }


    
}
