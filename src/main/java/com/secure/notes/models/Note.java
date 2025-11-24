package com.secure.notes.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity//MAPEA LOS DATOS A UNA TABLA EN LA BASE DE DATOS
@Data //GENERA AUTOMATICAMENTE GETTERS, SETTERS, TOSTRING, HASHCODE Y EQUALS
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //INDICA QUE SU VALOR SE GENERA DE MANERA AUTOMATICA Y QUE SE HACE DE AUTOINCREMENTAL
    private Long id;

    @Lob //PUEDE ALMACENAR ESTA CAMPO UN "LARGE OBJECT" OBJETO GRANDE COMO TEXTO LARGO
    private String content;

    //GUARDA EL NOMBRE DEL USUARIO QUE HIZO LA NOTA
    private String ownerUsername;
}
