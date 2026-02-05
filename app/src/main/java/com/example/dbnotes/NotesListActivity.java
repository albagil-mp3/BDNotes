package com.example.dbnotes;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity que demuestra el uso de SimpleCursorAdapter
 * Implementa los conceptos del Sample 9.1 del documento SQLite Concepts 2
 */
public class NotesListActivity extends AppCompatActivity {

    private static final String TAG = "NotesListActivity";

    private ListView listViewNotes;
    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;
    private Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_list);

        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Todas las notas");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Inicializar vistas y helper
        listViewNotes = findViewById(R.id.listViewNotes);
        databaseHelper = new DatabaseHelper(this);

        // Configurar ListView con SimpleCursorAdapter
        setupListView();
    }

    private void setupListView() {
        // Obtener cursor para el adaptador
        // IMPORTANTE: La consulta DEBE incluir una columna "_id" para CursorAdapter
        cursor = databaseHelper.getCursorForAdapter();

        if (cursor != null) {
            // Columnas de origen en el cursor
            String[] from = {DatabaseHelper.COLUMN_TITLE, DatabaseHelper.COLUMN_DATE_CREATED};

            // Views de destino en el layout
            int[] to = {R.id.textTitle, R.id.textDate};

            // Crear el adaptador SimpleCursorAdapter
            adapter = new SimpleCursorAdapter(
                this,
                R.layout.note_list_item,  // Layout personalizado para cada item
                cursor,
                from,
                to,
                0
            );

            // Asignar adaptador al ListView
            listViewNotes.setAdapter(adapter);

            // Configurar listener para clicks en items
            listViewNotes.setOnItemClickListener((parent, view, position, id) -> {
                // El parámetro 'id' contiene el valor de la columna "_id"
                showNoteDetails((int) id);
                Log.d(TAG, "Selected note ID: " + id + " at position: " + position);
            });

            // Listener eliminado para evitar Toast informativos
            Log.d(TAG, "ListView setup complete with " + cursor.getCount() + " notes");
        } else {
            Toast.makeText(this, "Error cargando notas", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Cursor is null");
        }
    }

    private void showNoteDetails(int noteId) {
        // Obtener la nota completa usando el ID
        Note note = databaseHelper.getNote(noteId);

        if (note != null) {
            // Crear intent para mostrar detalles de la nota
            Intent intent = new Intent(this, NoteDetailActivity.class);
            intent.putExtra("note_id", noteId);
            intent.putExtra("note_title", note.getTitle());
            intent.putExtra("note_content", note.getContent());
            intent.putExtra("note_date", note.getDateCreated());
            startActivity(intent);

            Log.d(TAG, "Opening note details for: " + note.getTitle());
        } else {
            Toast.makeText(this, "Nota no encontrada", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.notes_list_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_refresh) {
            refreshList();
            return true;
        } else if (id == R.id.action_clear) {
            clearAllNotes();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private void refreshList() {
        if (cursor != null) {
            cursor.close();
        }

        cursor = databaseHelper.getCursorForAdapter();
        adapter.changeCursor(cursor);

        Log.d(TAG, "List refreshed with " + (cursor != null ? cursor.getCount() : 0) + " notes");
    }

    private void clearAllNotes() {
        databaseHelper.deleteAllNotes();
        refreshList();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Cerrar cursor para liberar recursos
        if (cursor != null && !cursor.isClosed()) {
            cursor.close();
            Log.d(TAG, "Cursor closed");
        }

        // Cerrar base de datos
        if (databaseHelper != null) {
            databaseHelper.close();
            Log.d(TAG, "Database helper closed");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refrescar la lista cuando la activity vuelve al primer plano
        refreshList();
    }
}
