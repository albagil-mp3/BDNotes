package com.example.dbnotes;

import android.content.Context;
import android.database.Cursor;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Test instrumentado para validar el funcionamiento de la base de datos SQLite
 * Este test se ejecuta en un dispositivo Android o emulador
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseInstrumentedTest {

    @Test
    public void useAppContext() {
        // Verificar que el contexto de la aplicación es correcto
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.dbnotes", appContext.getPackageName());
    }

    @Test
    public void testDatabaseOperations() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper dbHelper = new DatabaseHelper(appContext);

        // Limpiar datos previos
        dbHelper.deleteAllNotes();

        // Test: Insertar una nota
        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Note testNote = new Note("Nota de Prueba", "Contenido de la nota de prueba", currentDate);

        long insertId = dbHelper.addNote(testNote);
        assertTrue("La inserción debe devolver un ID válido", insertId != -1);

        // Test: Verificar que se insertó correctamente
        int count = dbHelper.getNotesCount();
        assertEquals("Debe haber exactamente 1 nota", 1, count);

        // Test: Obtener la nota insertada
        Note retrievedNote = dbHelper.getNote((int) insertId);
        assertNotNull("La nota debe existir", retrievedNote);
        assertEquals("El título debe coincidir", "Nota de Prueba", retrievedNote.getTitle());
        assertEquals("El contenido debe coincidir", "Contenido de la nota de prueba", retrievedNote.getContent());

        // Test: Obtener todas las notas
        List<Note> allNotes = dbHelper.getAllNotes();
        assertEquals("Debe devolver 1 nota", 1, allNotes.size());
        assertEquals("El título debe coincidir", "Nota de Prueba", allNotes.get(0).getTitle());

        // Test: Actualizar la nota
        retrievedNote.setTitle("Nota Actualizada");
        retrievedNote.setContent("Contenido actualizado");
        int updatedRows = dbHelper.updateNote(retrievedNote);
        assertEquals("Debe actualizar 1 fila", 1, updatedRows);

        // Verificar la actualización
        Note updatedNote = dbHelper.getNote((int) insertId);
        assertEquals("El título debe estar actualizado", "Nota Actualizada", updatedNote.getTitle());
        assertEquals("El contenido debe estar actualizado", "Contenido actualizado", updatedNote.getContent());

        // Test: Búsqueda de notas
        List<Note> searchResults = dbHelper.searchNotes("Actualizada");
        assertEquals("Debe encontrar 1 nota", 1, searchResults.size());

        searchResults = dbHelper.searchNotes("NoExiste");
        assertEquals("No debe encontrar notas", 0, searchResults.size());

        // Test: Eliminar la nota
        dbHelper.deleteNote((int) insertId);
        int countAfterDelete = dbHelper.getNotesCount();
        assertEquals("No debe haber notas después de eliminar", 0, countAfterDelete);

        // Test: Verificar que la nota ya no existe
        Note deletedNote = dbHelper.getNote((int) insertId);
        assertNull("La nota no debe existir después de eliminar", deletedNote);

        // Cerrar la base de datos
        dbHelper.close();
    }

    @Test
    public void testMultipleNotes() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper dbHelper = new DatabaseHelper(appContext);

        // Limpiar datos previos
        dbHelper.deleteAllNotes();

        // Insertar múltiples notas
        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        Note note1 = new Note("Primera Nota", "Contenido 1", currentDate);
        Note note2 = new Note("Segunda Nota", "Contenido 2", currentDate);
        Note note3 = new Note("Tercera Nota", "Contenido 3", currentDate);

        dbHelper.addNote(note1);
        dbHelper.addNote(note2);
        dbHelper.addNote(note3);

        // Verificar el conteo
        int totalCount = dbHelper.getNotesCount();
        assertEquals("Debe haber 3 notas", 3, totalCount);

        // Verificar que se obtienen todas las notas
        List<Note> allNotes = dbHelper.getAllNotes();
        assertEquals("Debe devolver 3 notas", 3, allNotes.size());

        // Test: Búsqueda parcial
        List<Note> searchResults = dbHelper.searchNotes("Nota");
        assertEquals("Debe encontrar las 3 notas que contienen 'Nota'", 3, searchResults.size());

        // Test: Eliminar todas las notas
        dbHelper.deleteAllNotes();
        int finalCount = dbHelper.getNotesCount();
        assertEquals("No debe haber notas después de eliminar todas", 0, finalCount);

        dbHelper.close();
    }


    @Test
    public void testNewDatabaseMethods() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper dbHelper = new DatabaseHelper(appContext);

        // Limpiar datos previos
        dbHelper.deleteAllNotes();

        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        // Test: addNoteWithExecSQL
        Note testNote = new Note("Test execSQL", "Contenido de prueba execSQL", currentDate);
        dbHelper.addNoteWithExecSQL(testNote);

        int count = dbHelper.getNotesCount();
        assertEquals("Debe haber 1 nota después de execSQL", 1, count);

        // Test: getNoteByIdRawQuery
        List<Note> allNotes = dbHelper.getAllNotes();
        Note firstNote = allNotes.get(0);

        Note retrievedNote = dbHelper.getNoteByIdRawQuery(firstNote.getId());
        assertNotNull("La nota debe existir usando rawQuery", retrievedNote);
        assertEquals("El título debe coincidir", "Test execSQL", retrievedNote.getTitle());

        // Test: getLatestNotes con LIMIT
        // Añadir más notas
        dbHelper.addNote(new Note("Nota 2", "Contenido 2", currentDate));
        dbHelper.addNote(new Note("Nota 3", "Contenido 3", currentDate));

        List<Note> latestNotes = dbHelper.getLatestNotes(2);
        assertEquals("Debe devolver exactamente 2 notas", 2, latestNotes.size());

        // Test: deleteNoteWithExecSQL
        int noteIdToDelete = firstNote.getId();
        dbHelper.deleteNoteWithExecSQL(noteIdToDelete);

        Note deletedNote = dbHelper.getNote(noteIdToDelete);
        assertNull("La nota debe haber sido eliminada", deletedNote);

        // Test: updateNoteTitle
        List<Note> remainingNotes = dbHelper.getAllNotes();
        if (!remainingNotes.isEmpty()) {
            Note noteToUpdate = remainingNotes.get(0);
            int rowsUpdated = dbHelper.updateNoteTitle(noteToUpdate.getId(), "Título Actualizado");
            assertEquals("Debe actualizar 1 fila", 1, rowsUpdated);

            Note updatedNote = dbHelper.getNote(noteToUpdate.getId());
            assertEquals("El título debe estar actualizado", "Título Actualizado", updatedNote.getTitle());
        }

        // Test: logAllNotes (verificar que no lance excepciones)
        try {
            dbHelper.logAllNotes();
            // Si llega aquí sin excepción, el test pasa
            assertTrue("logAllNotes ejecutado sin errores", true);
        } catch (Exception e) {
            fail("logAllNotes no debe lanzar excepciones: " + e.getMessage());
        }

        dbHelper.close();
    }

    @Test
    public void testCursorForAdapter() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseHelper dbHelper = new DatabaseHelper(appContext);

        // Limpiar datos previos
        dbHelper.deleteAllNotes();

        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        // Insertar algunas notas
        dbHelper.addNote(new Note("Título 1", "Contenido 1", currentDate));
        dbHelper.addNote(new Note("Título 2", "Contenido 2", currentDate));

        // Test: getCursorForAdapter
        Cursor cursor = dbHelper.getCursorForAdapter();
        assertNotNull("El cursor no debe ser null", cursor);

        // Verificar que tiene la columna "_id" requerida para SimpleCursorAdapter
        int idColumnIndex = cursor.getColumnIndex("_id");
        assertTrue("Debe tener columna '_id' para SimpleCursorAdapter", idColumnIndex >= 0);

        // Verificar que tiene las columnas esperadas
        int titleIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_TITLE);
        int contentIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_CONTENT);
        int dateIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_DATE_CREATED);

        assertTrue("Debe tener columna de título", titleIndex >= 0);
        assertTrue("Debe tener columna de contenido", contentIndex >= 0);
        assertTrue("Debe tener columna de fecha", dateIndex >= 0);

        // Verificar que se puede navegar
        assertEquals("Debe haber 2 registros", 2, cursor.getCount());

        cursor.close();
        dbHelper.close();
    }
}
