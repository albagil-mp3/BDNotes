package com.example.dbnotes;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity para mostrar los detalles completos de una nota
 * Complementa el ejemplo de SimpleCursorAdapter
 */
public class NoteDetailActivity extends AppCompatActivity {

    private TextView textTitle, textContent, textDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detalle de Nota");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Inicializar vistas
        textTitle = findViewById(R.id.textNoteTitle);
        textContent = findViewById(R.id.textNoteContent);
        textDate = findViewById(R.id.textNoteDate);

        // Obtener datos del Intent
        loadNoteData();
    }

    private void loadNoteData() {
        int noteId = getIntent().getIntExtra("note_id", -1);
        String title = getIntent().getStringExtra("note_title");
        String content = getIntent().getStringExtra("note_content");
        String date = getIntent().getStringExtra("note_date");

        // Mostrar datos en las vistas
        if (title != null) textTitle.setText(title);
        if (content != null && !content.isEmpty()) {
            textContent.setText(content);
        } else {
            textContent.setText("Sin contenido adicional");
        }
        if (date != null) textDate.setText("Creada: " + date);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
