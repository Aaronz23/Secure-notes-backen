package com.secure.notes.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

//ESTA ES UNA CLASE PERSONALIZADA DE MENAJE DE ERRORES DE AUTENTICACION EN UNA API SEGURA CON SPRING SECURITY Y JWT
@Component
//HACE LA IMPLEMNTACIO O MAS USA IGUAL LA CLASE DE "AuthenticationEntryPoint" PARA HACER EL MANEJADOR DE ERRORES PERSONALIZADOS DE ERROR
public class AuthEntryPointJwt  implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    @Override //HACE QUE SPRING REGISTRE ESTA CLASE AUTOMATICAMENTE COMO UN BEAN

    //ESTE METODO SE EJECUTA CUANDO HAY UN INTENTO DE ACCESO NO AUTORIZADO
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        //REGISTRA CON "logger" EL ERROR EN CONSOLA
        logger.error("Unauthorized error: {}", authException.getMessage());
        System.out.println(authException);

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);


        //ARMA EL CUERPO DEL JSON A MOSTRAR
        final Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("error", "Unauthorized");
        body.put("message", authException.getMessage());
        body.put("path", request.getServletPath());


        //ENVIA LA RESPUESTA EN FORMATO JSON USANDO LA LIBRERIA DE JACKSON Y LO ENVI AL CLIENTE
        final ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getOutputStream(), body);

    }
}
