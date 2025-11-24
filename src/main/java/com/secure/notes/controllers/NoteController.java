package com.secure.notes.controllers;

import com.secure.notes.models.Note;
import com.secure.notes.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController //MARCA ESTA CLASE COMO CONTROLADOR REST TODOS LOS METODOS DEVUELVEN DIRECTAMENTE DATOS(NO VISTAS HTML), Y OBJETOS SON AUTOMATICAMENTE SERILIZADOS A JSON
@RequestMapping("/api/notes") //TODOS LOS ENDPOINTS DEFINIDOS EN ESTA CLASE TENDRAN LA URL BASE
public class NoteController {

    @Autowired //SE INYECTA EL SERVICIO DE ESTA CLASE
    private NoteService noteService;


    @PostMapping
    public Note crearNote(@RequestBody String content, //SON LOS TIPOS DE METODOS A USAR EN EL POSTMAN O PARA PROBAR EL ENDPOINT
                          @AuthenticationPrincipal UserDetails userDetails //SPRING INYECTA EL USUARIO AUTENTICADO ACTUALMENTE
    ) {
        String username = userDetails.getUsername();
        System.out.printf("User details: " + username);
        return noteService.createNoteForUser(username, content); //RETONRA LA NOTA RECIEN CREADA ASOSIADA AL USUARIO
    }

    @GetMapping
    //DEVUELVE LA LISTA DE NOTAS DEL USUARIO AUTENTICADO
    public List<Note> gesUserNotes(@AuthenticationPrincipal UserDetails userDetails //SPRING INYECTA EL USUARIO AUTENTICADO ACTUALMENTE
    ) {
       String username = userDetails.getUsername();
        System.out.printf("User details: " + username);
        return noteService.getNotesForUser(username);
    }

    @PutMapping("/{noteId}")
    //ACTUALIZA LA NOTA DEL USUARIO AL QUE LE PERTENECE
    public Note updateNote(@PathVariable Long noteId, //LA VARIABLE A NECESITAR PARA PODER HACER EL UPDATE
                            @RequestBody String content, //LO QUE DEBE DE CONTENER LA PETICION
                            @AuthenticationPrincipal UserDetails userDetails //SPRING INYECTA EL USUARIO AUTENTICADO ACTUALMENTE
    ){
        String username = userDetails.getUsername();
        return noteService.updateNoteForUser(noteId, content, username);
    }

    //HACE LA ELIMINACION DE LA NOTA
    @DeleteMapping("/{noteId}")
    public void deleteNote(@PathVariable Long noteId, //LA VARIABLE A NECESITAR PARA PODER HACER EL DELETE
                           @AuthenticationPrincipal UserDetails userDetails //SPRING INYECTA EL USUARIO AUTENTICADO ACTUALMENTE
    ){
        String username = userDetails.getUsername();
        noteService.deleteNoteForUser(noteId, username);
    }


}
