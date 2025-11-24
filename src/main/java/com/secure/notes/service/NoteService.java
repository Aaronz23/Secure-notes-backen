package com.secure.notes.service;

import com.secure.notes.models.Note;

import java.util.List;
//EN ESTA CLASE SOLO SE DEFIEN EL METODO Y SUS PARAMETROS QUE NECESITA ESTOS METODOS, POR ESO SE HACE LA IMPLEMENTACION EN "NoteServiceImpl" PARA QUE EN ESA CLASE CUMPLA O TENGA EL FUNCIONAMIENTO DE ESTOS METODOS
//DEFINE LAS OPERACIONES QUE SE DEBEN DE REALIZAR Y NO SE AGREGA LA FUNCIONALIDAD COMO TAL, ES POR ELLO QUE SE HACE IMPLEMENTACION EN "NoteServiceImpl" EN ESA CLASE COMO TAL SI HACE FUNCIONALIDAD
//ESTA CLASE ES COMO EL ESQUELETO Y LA DE "NoteServiceImple" ES EL CUERPO COMPLETO YA CON ORGNANOS Y ASI Y ADEMAS NO VA EN INTERFAZE VA EN IMPLEMENTACION
public interface NoteService {

    Note createNoteForUser(String username, String content);

    Note updateNoteForUser(Long noteId,String content, String username);

    void deleteNoteForUser(Long noteId, String username);

    List<Note> getNotesForUser(String username);

}
