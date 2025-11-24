package com.secure.notes.security.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;


//ESTA CLASE ESTA RELACIONADA DIRECTAMENTE CON EL MODULO DE SGURIDAD Y REPRESENTA UNA RESPUESTA DEL SISTEMA EN UN PROCESO DE AUTENTICACION
@Setter //GENERA AUTOMATICAMENTE EL METODO this.username = username;
@Getter //GENERA AUTOMATICAMENTE EL METODO this.username;
public class LoginResponse {

    private String jwtToken;
    private String username;
    private List<String> roles;

    public LoginResponse(String username, List<String> roles, String jwtToken){
        this.username = username;
        this.roles = roles;
        this.jwtToken = jwtToken;
    }
}
