package com.example.dbnotes;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity principal para gestionar las notas
 * Demuestra el uso de SQLite en Android siguiendo los patrones del documento
 */
public class MainActivity extends AppCompatActivity {


    private DatabaseHelper databaseHelper;
    private LinearLayout notesContainer;
    private EditText editTextTitle, editTextContent;
    private Button buttonAdd, buttonSearch;
    private Spinner spinnerNotes;
    private boolean isSpinnerInitializing = false;

    // Clase para representar elementos del spinner
    private static class SpinnerItem {
        public final int id;
        public final String title;
        public final boolean isAllNotes;

        public SpinnerItem(int id, String title, boolean isAllNotes) {
            this.id = id;
            this.title = title;
            this.isAllNotes = isAllNotes;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar el helper de la base de datos
        databaseHelper = new DatabaseHelper(this);


        // Inicializar vistas
        initViews();

        // Configurar listeners
        setupClickListeners();

        // Actualizar el Spinner (esto ya carga las notas internamente)
        updateSpinner();
    }

    /**
     * Configura el Spinner con ArrayAdapter incluyendo opción "Todas las notas"
     * Modifica el concepto del Sample 9.1 para incluir opción especial
     */
    private void setupNotesSpinner() {
        // Marcar que se está inicializando el Spinner
        isSpinnerInitializing = true;

        // Crear lista de elementos para el spinner
        List<SpinnerItem> spinnerItems = new ArrayList<>();

        // Añadir la opción especial "Todas las notas" al inicio
        spinnerItems.add(new SpinnerItem(-1, "Todas las notas", true));

        // Obtener todas las notas de la base de datos
        List<Note> notes = databaseHelper.getAllNotes();

        // Añadir cada nota individual al spinner
        for (Note note : notes) {
            spinnerItems.add(new SpinnerItem(note.getId(), note.getTitle(), false));
        }

        // Crear adaptador con los elementos
        ArrayAdapter<SpinnerItem> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            spinnerItems
        );

        // Layout para el dropdown
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Asignar el adaptador al Spinner
        spinnerNotes.setAdapter(adapter);

        // Configurar listener para selección
        spinnerNotes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Solo responder si NO se está inicializando el Spinner
                if (!isSpinnerInitializing) {
                    SpinnerItem selectedItem = (SpinnerItem) parent.getItemAtPosition(position);

                    if (selectedItem.isAllNotes) {
                        // Mostrar todas las notas
                        loadAllNotes(); // Sin Toast
                    } else {
                        // Mostrar nota específica
                        Note selectedNote = databaseHelper.getNote(selectedItem.id);
                        if (selectedNote != null) {
                            List<Note> selectedNoteList = java.util.Arrays.asList(selectedNote);
                            displayNotes(selectedNoteList);
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No hacer nada cuando no hay selección
            }
        });

        // Establecer "Todas las notas" como selección inicial si hay notas
        if (notes.size() > 0) {
            spinnerNotes.setSelection(0); // Seleccionar "Todas las notas"
            loadAllNotes(); // Cargar todas las notas sin Toast al inicio
        } else {
            // Si no hay notas, mostrar mensaje apropiado
            setupEmptySpinner();
        }

        // Marcar que la inicialización ha terminado
        isSpinnerInitializing = false;
    }

    /**
     * Configura un spinner vacío cuando no hay notas
     */
    private void setupEmptySpinner() {
        String[] emptyData = {"No hay notas disponibles"};
        android.widget.ArrayAdapter<String> emptyAdapter = new android.widget.ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_item,
            emptyData
        );
        emptyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNotes.setAdapter(emptyAdapter);
    }

    /**
     * Actualiza el Spinner cuando se añaden/eliminan notas
     */
    private void updateSpinner() {
        // Simplemente reconfigurar el Spinner con datos actualizados
        setupNotesSpinner();
    }

    private void initViews() {
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextContent = findViewById(R.id.editTextContent);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonSearch = findViewById(R.id.buttonSearch);
        spinnerNotes = findViewById(R.id.spinnerNotes);
        notesContainer = findViewById(R.id.notesContainer);

        // No llamar setupNotesSpinner() aquí, se llama en onCreate() después
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(v -> addNote());
        buttonSearch.setOnClickListener(v -> showSelectedNote());
    }

    private void addNote() {
        String title = editTextTitle.getText().toString().trim();
        String content = editTextContent.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, R.string.title_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear fecha actual
        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                                                 Locale.getDefault()).format(new Date());

        // Crear nueva nota
        Note note = new Note(title, content, currentDate);

        // Añadir a la base de datos
        long id = databaseHelper.addNote(note);

        if (id != -1) {
            // Limpiar campos
            editTextTitle.setText("");
            editTextContent.setText("");

            // Recargar todas las notas y actualizar Spinner
            loadAllNotes();
            updateSpinner();
        } else {
            Toast.makeText(this, R.string.note_add_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAllNotes() {
        List<Note> notes = databaseHelper.getAllNotes();
        displayNotes(notes);
    }

    private void displayNotes(List<Note> notes) {
        // Limpiar contenedor
        notesContainer.removeAllViews();

        if (notes.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText(R.string.no_notes_available);
            emptyView.setPadding(16, 16, 16, 16);
            emptyView.setTextSize(16);
            notesContainer.addView(emptyView);
            return;
        }

        for (Note note : notes) {
            View noteView = createNoteView(note);
            notesContainer.addView(noteView);
        }
    }

    private View createNoteView(Note note) {
        LinearLayout noteLayout = new LinearLayout(this);
        noteLayout.setOrientation(LinearLayout.VERTICAL);
        noteLayout.setPadding(16, 16, 16, 16);
        noteLayout.setBackgroundColor(0xFFE8E8E8);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 0, 0, 16);
        noteLayout.setLayoutParams(layoutParams);

        // Título
        TextView titleView = new TextView(this);
        titleView.setText(note.getTitle());
        titleView.setTextSize(18);
        titleView.setTextColor(0xFF000000);
        titleView.setPadding(0, 0, 0, 8);
        noteLayout.addView(titleView);

        // Contenido
        if (note.getContent() != null && !note.getContent().isEmpty()) {
            TextView contentView = new TextView(this);
            contentView.setText(note.getContent());
            contentView.setTextSize(14);
            contentView.setTextColor(0xFF666666);
            contentView.setPadding(0, 0, 0, 8);
            noteLayout.addView(contentView);
        }

        // Fecha
        TextView dateView = new TextView(this);
        dateView.setText(getString(R.string.note_created_on, note.getDateCreated()));
        dateView.setTextSize(12);
        dateView.setTextColor(0xFF999999);
        dateView.setPadding(0, 0, 0, 8);
        noteLayout.addView(dateView);

        // Botones de acción
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

        Button editButton = new Button(this);
        editButton.setText(R.string.edit_button);
        editButton.setOnClickListener(v -> editNote(note));
        buttonLayout.addView(editButton);

        Button deleteButton = new Button(this);
        deleteButton.setText(R.string.delete_button);
        deleteButton.setOnClickListener(v -> showDeleteNoteConfirmation(note.getId()));
        buttonLayout.addView(deleteButton);

        noteLayout.addView(buttonLayout);

        return noteLayout;
    }

    private void editNote(Note note) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.edit_note_title);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        final EditText titleInput = new EditText(this);
        titleInput.setHint("Título");
        titleInput.setText(note.getTitle());
        layout.addView(titleInput);

        final EditText contentInput = new EditText(this);
        contentInput.setHint("Contenido");
        contentInput.setText(note.getContent());
        layout.addView(contentInput);

        builder.setView(layout);

        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String newTitle = titleInput.getText().toString().trim();
            String newContent = contentInput.getText().toString().trim();

            if (newTitle.isEmpty()) {
                Toast.makeText(this, R.string.title_required, Toast.LENGTH_SHORT).show();
                return;
            }

            // Actualizar la nota
            note.setTitle(newTitle);
            note.setContent(newContent);
            note.setDateCreated(new SimpleDateFormat("dd/MM/yyyy HH:mm",
                                                   Locale.getDefault()).format(new Date()));

            int rowsAffected = databaseHelper.updateNote(note);

            if (rowsAffected > 0) {
                loadAllNotes();
                updateSpinner();
            } else {
                Toast.makeText(this, R.string.note_update_error, Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void showDeleteNoteConfirmation(int noteId) {
        new AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_note)
            .setPositiveButton(R.string.yes, (dialog, which) -> {
                databaseHelper.deleteNote(noteId);
                loadAllNotes();
                updateSpinner();
            })
            .setNegativeButton(R.string.no, null)
            .show();
    }

    private void showDeleteAllConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.confirm_delete_title)
            .setMessage(R.string.confirm_delete_all)
            .setPositiveButton(R.string.yes, (dialog, which) -> {
                databaseHelper.deleteAllNotes();
                loadAllNotes();
                updateSpinner();
            })
            .setNegativeButton(R.string.no, null)
            .show();
    }

    /**
     * Muestra la nota seleccionada en el Spinner o todas las notas si está seleccionado "Todas las notas"
     */
    private void showSelectedNote() {
        // Obtener la posición seleccionada
        int selectedPosition = spinnerNotes.getSelectedItemPosition();

        if (selectedPosition == AdapterView.INVALID_POSITION) {
            Toast.makeText(this, "No hay ninguna nota seleccionada", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener el elemento seleccionado
        SpinnerItem selectedItem = (SpinnerItem) spinnerNotes.getSelectedItem();

        if (selectedItem == null) {
            Toast.makeText(this, "No hay notas disponibles para mostrar", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedItem.isAllNotes) {
            // Mostrar todas las notas
            loadAllNotes(); // Sin Toast
        } else {
            // Mostrar nota específica
            Note selectedNote = databaseHelper.getNote(selectedItem.id);

            if (selectedNote != null) {
                List<Note> selectedNoteList = java.util.Arrays.asList(selectedNote);
                displayNotes(selectedNoteList);
            } else {
                Toast.makeText(this, "Error: No se pudo cargar la nota seleccionada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_view_list) {
            openListView();
            return true;
        } else if (id == R.id.action_delete_all) {
            showDeleteAllConfirmation();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private void openListView() {
        Intent intent = new Intent(this, NotesListActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Cerrar la conexión a la base de datos
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
