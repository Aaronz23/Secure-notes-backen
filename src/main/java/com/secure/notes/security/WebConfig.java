package com.secure.notes.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Map;
import java.util.Properties;


//ESTA CLASE ES LA QUE PERMITE QUE EL FRONT Y EL BACK PUEDAN COMUNICARSE SIN QUE SE BLOQUEE LA CONEXION POR SEGURIDAD
//
@Configuration //ES PARA DEFINIR QUE TIENE CONFIGURACIONES ESPECIALES PARA EL PROYECTO
public class WebConfig implements WebMvcConfigurer {

    @Value("${frontend.url}")
    private String frontendUrl;

    @Value("${spring.mail.host}")
    private String mailHost;

    @Value("${spring.mail.port}")
    private int mailPort;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(mailHost);
        mailSender.setPort(mailPort);
        mailSender.setUsername(mailUsername);
        mailSender.setPassword(mailPassword);

        Properties props = mailSender.getJavaMailProperties();
        props.putAll(Map.of(
                "mail.smtp.auth", "true",
                "mail.smtp.starttls.enable", "true",
                "mail.debug", "true" // Solo para desarrollo
        ));

        return mailSender;
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") //PERMITE TODAS LAS RUTAS DEL BACKEND
                        .allowedOrigins(frontendUrl) //SOLO PERMITE PETICIONES QUE VENGAN DEL FRONTEND
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") //PERMITE LAS PETICIONES CON METODOS HTTP
                        .allowedHeaders("*") //ACEPTA CUALQUIER CABECERA HTTP COMO "Authorization, content-type etc"
                        .allowCredentials(true)//PERMITE ENVIAR COOKIES, HEADERS DE AUTHORIZATION ETC QUE SON LAS DE POSTMAN
                        .maxAge(3600); //GUARDA ESTA CONFIGURACION EN CACHE POR 1 HORA, ASI NO SE TIENE QUE RECALCULAR EN CADA PETICION
            }
        };
    }
}
