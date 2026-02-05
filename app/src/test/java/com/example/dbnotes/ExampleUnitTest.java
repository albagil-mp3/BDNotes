package com.example.dbnotes;

import org.junit.Test;

import static org.junit.Assert.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Test unitario para validar la funcionalidad básica de las clases modelo
 * Estos tests se ejecutan en la JVM local y son más rápidos
 */
public class ExampleUnitTest {

    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void testNoteCreation() {
        // Test: Constructor vacío
        Note emptyNote = new Note();
        assertNotNull("La nota no debe ser null", emptyNote);
        assertEquals("ID por defecto debe ser 0", 0, emptyNote.getId());

        // Test: Constructor con parámetros
        String testDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Note note = new Note("Test Title", "Test Content", testDate);

        assertEquals("El título debe coincidir", "Test Title", note.getTitle());
        assertEquals("El contenido debe coincidir", "Test Content", note.getContent());
        assertEquals("La fecha debe coincidir", testDate, note.getDateCreated());

        // Test: Constructor completo con ID
        Note noteWithId = new Note(1, "Title with ID", "Content with ID", testDate);
        assertEquals("El ID debe coincidir", 1, noteWithId.getId());
        assertEquals("El título debe coincidir", "Title with ID", noteWithId.getTitle());
    }

    @Test
    public void testNoteSettersAndGetters() {
        Note note = new Note();

        // Test setters y getters
        note.setId(123);
        assertEquals("ID debe ser 123", 123, note.getId());

        note.setTitle("Nuevo Título");
        assertEquals("Título debe coincidir", "Nuevo Título", note.getTitle());

        note.setContent("Nuevo Contenido");
        assertEquals("Contenido debe coincidir", "Nuevo Contenido", note.getContent());

        String newDate = "01/01/2024 12:00";
        note.setDateCreated(newDate);
        assertEquals("Fecha debe coincidir", newDate, note.getDateCreated());
    }

    @Test
    public void testNoteToString() {
        String testDate = "01/01/2024 12:00";
        Note note = new Note(1, "Test Title", "Test Content", testDate);

        String noteString = note.toString();

        // Verificar que el toString contiene la información esperada
        assertTrue("ToString debe contener el ID", noteString.contains("id=1"));
        assertTrue("ToString debe contener el título", noteString.contains("title='Test Title'"));
        assertTrue("ToString debe contener el contenido", noteString.contains("content='Test Content'"));
        assertTrue("ToString debe contener la fecha", noteString.contains("dateCreated='01/01/2024 12:00'"));
    }

    @Test
    public void testNoteWithNullValues() {
        // Test: Nota con valores null (simulando casos edge)
        Note note = new Note(1, null, null, null);

        assertEquals("ID debe ser correcto", 1, note.getId());
        assertNull("Título debe ser null", note.getTitle());
        assertNull("Contenido debe ser null", note.getContent());
        assertNull("Fecha debe ser null", note.getDateCreated());

        // Test: Setear valores desde null
        note.setTitle("Título desde null");
        note.setContent("Contenido desde null");
        note.setDateCreated("Fecha desde null");

        assertEquals("Título debe actualizarse", "Título desde null", note.getTitle());
        assertEquals("Contenido debe actualizarse", "Contenido desde null", note.getContent());
        assertEquals("Fecha debe actualizarse", "Fecha desde null", note.getDateCreated());
    }

    @Test
    public void testDateFormatting() {
        // Test: Verificar que el formato de fecha es consistente
        Date now = new Date();
        String formattedDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(now);

        assertNotNull("Fecha formateada no debe ser null", formattedDate);
        assertTrue("Fecha debe tener el formato correcto", formattedDate.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}"));

        Note note = new Note("Test", "Test", formattedDate);
        assertEquals("La fecha debe conservarse", formattedDate, note.getDateCreated());
    }
}