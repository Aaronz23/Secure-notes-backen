package com.secure.notes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


//ESTA ES LA CLASE PRINCIPAL DEL PORYECTO, DONDE SE VA A EJECUTAR POR COMPLETO

//ESTA ES UNA ANOTACION CONBINADA POR TRES PARTES:
//@CONFIGURATION: PERMITE CONFIGURAR A SPRING BOOT AUTOMATICAMENTE

//@ENABLEAUTOCONFIGURATION: PERMITE A SPRING BOOT CONFIGURAR AUTOMATICAMENTE MUCHAS COSAS QUE SE TIENE (POR EJEMPLO: JPA, WEB, SECURITY ETC, ETC)

//@COMPONENTSCAN: SE ESCANEAN LOS PAQUETES PARA ENCONTRAR BEANS, CONTROLADORES, SERVICIOS ETC

@SpringBootApplication
public class NotesApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotesApplication.class, args);

    }
}