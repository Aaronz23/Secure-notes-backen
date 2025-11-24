package com.secure.notes.util;

import com.secure.notes.models.User;
import com.secure.notes.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {

    @Autowired
    UserRepository userRepository;

    //ESTE METODO ES UTIL PARA QUE EL ID DEL USUARIO ACTUALMENTE LOGGEADO, POR EJMPLO, PARA REGISTRAR QUIEN LO CREO O MODIFICO UN RECURSO
    public Long loggedInUserId(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByUserName(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getUserId();
    }

    //ESTE METODO SE NECESITA CUANDO SE ACCEDE A TODAS LAS PROPIEDADES DEL USUARIO LOGGEADO COMO SU ROL, EMAIL, NOMBRE
    public User loggedInUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUserName(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
