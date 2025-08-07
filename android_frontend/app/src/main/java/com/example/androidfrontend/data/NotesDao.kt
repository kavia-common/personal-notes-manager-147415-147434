package com.example.androidfrontend.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import com.example.androidfrontend.model.Note
import com.example.androidfrontend.model.Category

/**
 * PUBLIC_INTERFACE
 * Data Access Object for notes and categories.
 */
class NotesDao(context: Context) {
    private val dbHelper = NotesDatabaseHelper(context)

    fun getAllNotes(query: String? = null, categoryId: Long? = null): List<Note> {
        val db = dbHelper.readableDatabase
        val notes = mutableListOf<Note>()
        var selection = ""
        val selectionArgs = mutableListOf<String>()

        if (!query.isNullOrEmpty()) {
            selection += "title LIKE ?"
            selectionArgs.add("%$query%")
        }
        if (categoryId != null && categoryId > 0) {
            if (selection.isNotEmpty()) selection += " AND "
            selection += "category_id=?"
            selectionArgs.add(categoryId.toString())
        }
        val cursor = db.query(
            "notes",
            null,
            if (selection.isEmpty()) null else selection,
            if (selectionArgs.isEmpty()) null else selectionArgs.toTypedArray(),
            null, null,
            "updated_at DESC"
        )
        if (cursor != null && cursor.moveToFirst()) {
            do notes.add(noteFromCursor(cursor)) while (cursor.moveToNext())
            cursor.close()
        }
        return notes
    }

    fun getNoteById(id: Long): Note? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            "notes",
            null,
            "id=?",
            arrayOf(id.toString()),
            null, null, null
        )
        return if (cursor != null && cursor.moveToFirst()) {
            val note = noteFromCursor(cursor)
            cursor.close(); note
        } else null
    }

    fun insertNote(note: Note): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("title", note.title)
            put("content", note.content)
            put("category_id", note.categoryId)
            put("created_at", note.createdAt)
            put("updated_at", note.updatedAt)
        }
        return db.insert("notes", null, values)
    }

    fun updateNote(note: Note): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("title", note.title)
            put("content", note.content)
            put("category_id", note.categoryId)
            put("updated_at", System.currentTimeMillis())
        }
        return db.update("notes", values, "id=?", arrayOf(note.id.toString()))
    }

    fun deleteNote(id: Long): Int {
        val db = dbHelper.writableDatabase
        return db.delete("notes", "id=?", arrayOf(id.toString()))
    }

    fun getAllCategories(): List<Category> {
        val db = dbHelper.readableDatabase
        val categories = mutableListOf<Category>()
        val cursor = db.query("categories", null, null, null, null, null, "name ASC")
        if (cursor != null && cursor.moveToFirst()) {
            do categories.add(Category(cursor.getLong(0), cursor.getString(1))) while (cursor.moveToNext())
            cursor.close()
        }
        return categories
    }

    fun insertCategory(name: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply { put("name", name) }
        return db.insert("categories", null, values)
    }

    fun deleteCategory(id: Long): Int {
        val db = dbHelper.writableDatabase
        db.execSQL("UPDATE notes SET category_id=1 WHERE category_id=$id")
        return db.delete("categories", "id=?", arrayOf(id.toString()))
    }

    private fun noteFromCursor(cursor: Cursor): Note {
        return Note(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
            content = cursor.getString(cursor.getColumnIndexOrThrow("content")),
            categoryId = cursor.getLong(cursor.getColumnIndexOrThrow("category_id")),
            updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at")),
            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
        )
    }
}
