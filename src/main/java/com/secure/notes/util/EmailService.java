package com.secure.notes.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


//ESTA ES UNA CLASE QUE SE PUEDE CONSIDERAR AUXILIAR QUE TIENE FUNCIONALIDADES REUTILIZABLES Y GENERALES
@Service
public class EmailService {

    @Autowired //INYECTA LA DEPENDENCIA
    private JavaMailSender mailSender;

    @Autowired
    private JavaMailSender javaMailSender;

    public void sendPasswordResetEmail(String to, String resetUrl){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset Request");
        message.setText("Click the link to reset your password: " + resetUrl);
        mailSender.send(message);
    }
}
