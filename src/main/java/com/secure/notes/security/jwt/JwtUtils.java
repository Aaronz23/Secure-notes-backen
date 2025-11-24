package com.secure.notes.security.jwt;


import com.secure.notes.security.service.UserDetailsImpl;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;

@Component //ENCAPSULA TODA LA LOGICA PARA TRABAJAR CON TOKENS JWT(JSON WEB TOKEN) DENTRO DE LA APLICACION DE SPRING BOOT
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    //SE DEFINEN ESTAS PROPIEDADES EN EL ARCHIVO DEL "application.properties"
    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;

    @Value("${spring.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        logger.debug("Authorization Header: {}", bearerToken);
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Remove Bearer prefix
        }
        return null;
    }

    //GENERA UN TOKEN JWT USANDO DATOS DEL USUARIO AUTENTICADO
    public String generateTokenFromUsername(UserDetailsImpl userDetails) {
        String username = userDetails.getUsername();
        String roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.joining(","));
        //CREA EL JWT CON:
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .claim("is2faEnabled", userDetails.is2faEnabled()) //AUTENTICACION EN DOS PASOS
                .issuedAt(new Date()) //FECHA INICIO
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs)) //FECHA DE EXPIRACION
                .signWith(key()) //FIRMA CON UNA CLAVE SECRETA
                .compact();
    }

    //ESTE METODO LEE EL TOKEN JWT DESDE LA CABECERA HTTP
    public String getUserNameFromJwtToken(String token) {
        //BUSCA EL ENCABEZADO "Authorization: Bearer <toke>" PARA LAS PRUEBAS EN POSTMAN
        //Y SI EXISTE Y COMIENZA CON "Bearer" LO LIMPIA
        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build().parseSignedClaims(token)
                .getPayload().getSubject();
    }

    //DEVUELVE LA CLAVE SECRETA PARA FIRMAR/VERIFICA EL TOKEN
    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    //ESTE METODO VERIFICA QUE EL TOKEN SEA VALIDO
    public boolean validateJwtToken(String authToken) {
        try {
            System.out.println("Validate");

            //SI EL TOKEN ES VALIDO MANDA LA EXCEPCION DE VALIDO, PERO NO ES VALIDO MANDA LAS SIGUEINTES EXCEPCIONES
            Jwts.parser().verifyWith((SecretKey) key())
                    .build().parseSignedClaims(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }
}


