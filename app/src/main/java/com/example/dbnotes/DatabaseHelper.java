package com.example.dbnotes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase helper para gestionar la base de datos SQLite de notas
 * Siguiendo los patrones mostrados en los ejemplos del documento
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Constantes de la base de datos
    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 1;

    // Constantes de la tabla (públicas para SimpleCursorAdapter)
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_DATE_CREATED = "date_created";

    // SQL para crear la tabla
    private static final String CREATE_TABLE_NOTES =
        "CREATE TABLE " + TABLE_NOTES + "(" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_TITLE + " TEXT NOT NULL, " +
        COLUMN_CONTENT + " TEXT, " +
        COLUMN_DATE_CREATED + " TEXT" +
        ")";

    private static final String TAG = "DatabaseHelper";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "Creating table: " + CREATE_TABLE_NOTES);
        db.execSQL(CREATE_TABLE_NOTES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion +
               ", which will destroy all old data");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    /**
     * Añade una nueva nota a la base de datos
     */
    public long addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_DATE_CREATED, note.getDateCreated());

        long id = db.insert(TABLE_NOTES, null, values);
        db.close();

        Log.d(TAG, "Note added with ID: " + id);
        return id;
    }

    /**
     * Obtiene una nota por su ID
     */
    public Note getNote(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_NOTES,
            new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_DATE_CREATED},
            COLUMN_ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null);

        Note note = null;
        if (cursor != null && cursor.moveToFirst()) {
            note = new Note(
                cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED))
            );
            cursor.close();
        }

        db.close();
        return note;
    }

    /**
     * Obtiene todas las notas de la base de datos
     */
    public List<Note> getAllNotes() {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NOTES + " ORDER BY " +
                                   COLUMN_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED))
                );
                notesList.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notesList;
    }

    // ================= MÉTODOS ADICIONALES - SQLITE CONCEPTS PARTE 2 =================

    /**
     * Método de inserción usando execSQL() en lugar de insert()
     * Demuestra el concepto del Sample 4.1 del documento
     */
    public void addNoteWithExecSQL(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();

        String sql = "INSERT INTO " + TABLE_NOTES +
                     " (" + COLUMN_TITLE + ", " + COLUMN_CONTENT + ", " + COLUMN_DATE_CREATED + ") " +
                     " VALUES (?, ?, ?)";

        Object[] bindArgs = {note.getTitle(), note.getContent(), note.getDateCreated()};

        try {
            db.execSQL(sql, bindArgs);
            Log.d(TAG, "Note added using execSQL");
        } catch (Exception e) {
            Log.e(TAG, "Error adding note with execSQL", e);
        } finally {
            db.close();
        }
    }

    /**
     * Método de eliminación usando execSQL() en lugar de delete()
     * Demuestra el concepto del Sample 4.2 del documento
     */
    public void deleteNoteWithExecSQL(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            String[] args = {String.valueOf(id)};
            db.execSQL("DELETE FROM " + TABLE_NOTES + " WHERE " + COLUMN_ID + "=?", args);
            Log.d(TAG, "Note deleted using execSQL, ID: " + id);
        } catch (Exception e) {
            Log.e(TAG, "Error deleting note with execSQL", e);
        } finally {
            db.close();
        }
    }

    /**
     * Consulta usando rawQuery() con parámetros
     * Demuestra el concepto del Sample 6.1 del documento
     */
    public Note getNoteByIdRawQuery(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Note note = null;

        try {
            String[] args = {String.valueOf(id)};
            String sql = "SELECT * FROM " + TABLE_NOTES + " WHERE " + COLUMN_ID + "=?";
            Cursor cursor = db.rawQuery(sql, args);

            if (cursor != null && cursor.moveToFirst()) {
                note = new Note(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED))
                );
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting note with rawQuery", e);
        } finally {
            db.close();
        }

        return note;
    }

    /**
     * Obtener notas limitadas usando query() con LIMIT
     * Demuestra el concepto del Sample 8.1 del documento
     */
    public List<Note> getLatestNotes(int limit) {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            Cursor cursor = db.query(
                TABLE_NOTES,                                    // table
                new String[]{COLUMN_ID, COLUMN_TITLE, COLUMN_CONTENT, COLUMN_DATE_CREATED}, // columns
                null,                                           // selection
                null,                                           // selectionArgs
                null,                                           // groupBy
                null,                                           // having
                COLUMN_ID + " DESC",                            // orderBy
                String.valueOf(limit)                           // limit
            );

            if (cursor.moveToFirst()) {
                do {
                    Note note = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED))
                    );
                    notesList.add(note);
                } while (cursor.moveToNext());
            }

            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "Error getting latest notes", e);
        } finally {
            db.close();
        }

        return notesList;
    }

    /**
     * Método para hacer log de todas las notas
     * Demuestra navegación completa por cursor - Sample 8.3
     */
    public void logAllNotes() {
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NOTES, null);

            Log.d(TAG, "Total notes in database: " + cursor.getCount());

            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                    String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED));

                    Log.d(TAG, "Note " + id + ": " + title + " - " + content + " (" + date + ")");

                } while (cursor.moveToNext());
            }

            cursor.close();
        } catch (Exception e) {
            Log.e(TAG, "Error logging all notes", e);
        } finally {
            db.close();
        }
    }

    /**
     * Obtener cursor para SimpleCursorAdapter
     * Necesario para usar con ListView/Spinner - Sample 9.1
     * IMPORTANTE: Debe incluir columna "_id"
     */
    public Cursor getCursorForAdapter() {
        SQLiteDatabase db = this.getReadableDatabase();

        // La consulta DEBE incluir una columna "_id" para CursorAdapter
        return db.rawQuery(
            "SELECT " + COLUMN_ID + " AS _id, " +
                       COLUMN_TITLE + ", " +
                       COLUMN_CONTENT + ", " +
                       COLUMN_DATE_CREATED +
            " FROM " + TABLE_NOTES +
            " ORDER BY " + COLUMN_ID + " DESC", null);
    }

    /**
     * Inserción múltiple con transacción
     * Demuestra uso de transacciones para operaciones batch
     */
    public boolean insertMultipleNotes(List<Note> notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.beginTransaction();
        try {
            for (Note note : notes) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_TITLE, note.getTitle());
                values.put(COLUMN_CONTENT, note.getContent());
                values.put(COLUMN_DATE_CREATED, note.getDateCreated());

                long id = db.insert(TABLE_NOTES, null, values);
                if (id == -1) {
                    // Error en inserción, cancelar transacción
                    Log.e(TAG, "Error inserting note in batch: " + note.getTitle());
                    return false;
                }
            }

            db.setTransactionSuccessful();
            Log.d(TAG, "Batch insert successful: " + notes.size() + " notes");
            return true;

        } catch (Exception e) {
            Log.e(TAG, "Error in batch insert", e);
            return false;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /**
     * Actualización usando query específico
     * Demuestra uso del método update() con WHERE clause
     */
    public int updateNoteTitle(int noteId, String newTitle) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, newTitle);

        int rowsAffected = db.update(TABLE_NOTES, values,
                                   COLUMN_ID + "=?",
                                   new String[]{String.valueOf(noteId)});
        db.close();

        Log.d(TAG, "Updated note title, rows affected: " + rowsAffected);
        return rowsAffected;
    }

    /**
     * Actualiza una nota existente
     */
    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_DATE_CREATED, note.getDateCreated());

        int rowsAffected = db.update(TABLE_NOTES, values,
                                   COLUMN_ID + "=?",
                                   new String[]{String.valueOf(note.getId())});
        db.close();

        Log.d(TAG, "Note updated, rows affected: " + rowsAffected);
        return rowsAffected;
    }

    /**
     * Elimina una nota por su ID
     */
    public void deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(TABLE_NOTES,
                                  COLUMN_ID + "=?",
                                  new String[]{String.valueOf(id)});
        db.close();

        Log.d(TAG, "Note deleted, rows affected: " + rowsDeleted);
    }

    /**
     * Elimina todas las notas de la base de datos
     */
    public void deleteAllNotes() {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(TABLE_NOTES, null, null);
        db.close();

        Log.d(TAG, "All notes deleted, rows affected: " + rowsDeleted);
    }

    /**
     * Obtiene el número total de notas
     */
    public int getNotesCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTES, null);
        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }

    /**
     * Busca notas por título o contenido
     */
    public List<Note> searchNotes(String searchQuery) {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_NOTES +
                      " WHERE " + COLUMN_TITLE + " LIKE ? OR " + COLUMN_CONTENT + " LIKE ?" +
                      " ORDER BY " + COLUMN_ID + " DESC";

        String searchPattern = "%" + searchQuery + "%";
        Cursor cursor = db.rawQuery(query, new String[]{searchPattern, searchPattern});

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_CREATED))
                );
                notesList.add(note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return notesList;
    }
}
