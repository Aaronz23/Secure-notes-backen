package com.secure.notes;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//SE LE DETALLE QUE SON CONTROLLERS OSEA ENDPOINTS EN LOS CUALES LA APLIACION DEBE DE PODER ACCESAR
@RestController
public class HelloController {

    //AQUI SE DECLARAN LOS METODOS O MAS BIEN LOS CONTROLLES O ENDPOINTS A DONDE VA A IR DIRECCIONADA LA APLIACION DEL LADO DEL BACKEND
    //SE DECLARA EL TIPO DE PETICION YA SEA DE TIPO: GET, POST, PUT, DELETE SON LAS MAS COMUNES, AQUI SE DECLARA EL TIPO DE METODO Y EL ENDPOINT Y LO QUE DEBE DE RETORNAR EN ESTE CASO ES UN MENSAJE DIFERENTE PARA CADA METODO

    @GetMapping("/hello")
    public String sayHello(){
        return "Hello";
    }


    @GetMapping("/contact")
    public String sayContact(){
        return "Contact";
    }


    @GetMapping("/hi")
    public String sayhi(){
        return "Hi";
    }
}

