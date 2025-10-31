package com.example.notesqlite

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NoteDatabaseHelper(context: Context): SQLiteOpenHelper(context,DATABASE_NAME,null,DATABASE_VERSION) {

    companion object{
        private const val DATABASE_NAME = "notesapp.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_NAME = "allnotes"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_CONTENT = "content"

        @Volatile
        private var INSTANCE: NoteDatabaseHelper? = null

        fun getInstance(context: Context): NoteDatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NoteDatabaseHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_TITLE + " TEXT," +
                COLUMN_CONTENT + " TEXT" + ")")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(
        db: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        val dropTableQuery = "DROP TABLE IF EXISTS $TABLE_NAME"
        db?.execSQL(dropTableQuery)
        onCreate(db)
    }

    /**
     * Inserta una nota y devuelve el id de la fila insertada, o -1 si falló.
     */
    fun insertNote(note: Note): Long{
        val db = this.writableDatabase
        return try {
            val values = android.content.ContentValues().apply {
                put(COLUMN_TITLE, note.title)
                put(COLUMN_CONTENT, note.content)
            }
            val rowId = db.insert(TABLE_NAME, null, values)
            rowId
        } catch (e: Exception) {
            e.printStackTrace()
            -1L
        } finally {
            db.close()
        }
    }

    /** Actualiza una nota existente; devuelve número de filas afectadas */
    fun updateNote(note: Note): Int {
        val db = this.writableDatabase
        return try {
            val values = android.content.ContentValues().apply {
                put(COLUMN_TITLE, note.title)
                put(COLUMN_CONTENT, note.content)
            }
            val rows = db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(note.id.toString()))
            rows
        } catch (e: Exception) {
            e.printStackTrace()
            0
        } finally {
            db.close()
        }
    }

    /** Elimina una nota por id; devuelve número de filas borradas */
    fun deleteNoteById(id: Int): Int {
        val db = this.writableDatabase
        return try {
            val rows = db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
            rows
        } catch (e: Exception) {
            e.printStackTrace()
            0
        } finally {
            db.close()
        }
    }

    /** Devuelve todas las notas guardadas en la base de datos */
    fun getAllNotes(): List<Note> {
        val notes = mutableListOf<Note>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_ID, $COLUMN_TITLE, $COLUMN_CONTENT FROM $TABLE_NAME", null)
        try {
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                    val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
                    val content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT))
                    notes.add(Note(id, title, content))
                } while (cursor.moveToNext())
            }
        } finally {
            cursor.close()
            db.close()
        }
        return notes
    }

}