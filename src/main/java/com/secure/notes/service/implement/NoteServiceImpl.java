package com.secure.notes.service.implement;


import com.secure.notes.models.Note;
import com.secure.notes.repositories.NoteRepository;
import com.secure.notes.service.AuditLogService;
import com.secure.notes.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
//ESTA CLASE DE LA IMPLEMENTACION HACE REFERENCIA A QUE DEBE DE CUMPLIR POR ASI DECIRLO EL CONTRATO DE "NoteService" AQUI SE DEFINE EL METODO LO QUE HACE EL METODO COMO TAL




//AQUI SE TRAEN LOS METODOS QUE HAY EN EL CONTROLLER CUANDO SE DEFINEN EL NOMBRE EN ESTE CASO
//ES ENCARGADA DE LA LOGICA DE NEGOCIO Y ES ENCARGADA DE IMPLEMENTAR LA INTERFAZ DE "NoteService" POR LO TANTO DEBE DE IMPLEMNTAR LOS METODOS DECLARADOS ALLI
//CREAR, ACTUALIZAR, ELIMINAR Y LISTAR NOTAS DE USUARIO
@Service
public class NoteServiceImpl implements NoteService {

    @Autowired //INYECTA LAS DEPENDENCIAS
    private NoteRepository noteRepository;

    @Autowired //INYECTA LAS DEPENDENCIAS
    private AuditLogService auditLogService;


    //AQUI VA A CREAR UNA NOTA CON LO REQUQUERIDO EN ESTE CASO ES "USERNAME" , "CONTENT" Y ESO LO MANDARA AL REPOSITORIO Y VA HACER UN RETURN DE GUARDARLO
    @Override //HACE UNA SOBRECARGA DE DATOS
    public Note createNoteForUser(String username, String content){
        Note note = new Note();
        note.setContent(content);
        note.setOwnerUsername(username);
        Note savedNote = noteRepository.save(note);
        auditLogService.logNoteCreation(username, note);
        return savedNote;
    }

    @Override //HACE UNA SOBRECARGA DE DATOS
    public Note updateNoteForUser(Long noteId, String conten, String username){
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new RuntimeException("Note not found"));
        note.setContent(conten);
        Note updateNote = noteRepository.save(note);
        auditLogService.logNoteUpdate(username, note);
        return updateNote;
    }

    @Override
    public void deleteNoteForUser(Long noteId, String username) {
        Note note = noteRepository.findById(noteId).orElseThrow(() -> new RuntimeException("Note not found"));
        auditLogService.logNoteDeletion(username, noteId);
        noteRepository.delete(note);
    }


    @Override
    public List<Note> getNotesForUser(String username) {
        List<Note> personalNotes = noteRepository.findByOwnerUsername(username);
        return personalNotes;
    }
}
