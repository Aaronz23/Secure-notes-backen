package com.secure.notes.security.response;


import lombok.Getter;
import lombok.Setter;

//ESTA CLASE ESTA RELACIONADA DIRECTAMENTE CON EL MODULO DE SGURIDAD Y REPRESENTA UNA RESPUESTA DEL SISTEMA EN UN PROCESO DE AUTENTICACION
@Setter //GENERA AUTOMATICAMENTE EL METODO this.message = message;
@Getter //GENERA AUTOMATICAMENTE EL METODO this.message = message;
public class MessageResponse {

    private String message;

    public MessageResponse(String message){
        this.message = message;
    }
}
