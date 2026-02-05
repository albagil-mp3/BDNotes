package com.example.dbnotes;

import androidx.annotation.NonNull;

/**
 * Clase modelo para representar una nota en la base de datos
 */
public class Note {
    private int id;
    private String title;
    private String content;
    private String dateCreated;

    // Constructor vacío
    public Note() {
    }

    // Constructor con parámetros
    public Note(String title, String content, String dateCreated) {
        this.title = title;
        this.content = content;
        this.dateCreated = dateCreated;
    }

    // Constructor con ID para notas existentes
    public Note(int id, String title, String content, String dateCreated) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.dateCreated = dateCreated;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    @NonNull
    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", dateCreated='" + dateCreated + '\'' +
                '}';
    }
}
