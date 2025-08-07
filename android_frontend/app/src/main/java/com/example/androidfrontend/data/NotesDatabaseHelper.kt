package com.example.androidfrontend.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// PUBLIC_INTERFACE
class NotesDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_CATEGORIES_TABLE)
        db.execSQL(CREATE_NOTES_TABLE)
        db.execSQL("INSERT INTO categories (name) VALUES ('Uncategorized')")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS notes")
        db.execSQL("DROP TABLE IF EXISTS categories")
        onCreate(db)
    }

    companion object {
        const val DATABASE_NAME = "notes.db"
        const val DATABASE_VERSION = 1

        const val CREATE_CATEGORIES_TABLE = """
            CREATE TABLE categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            )
        """

        const val CREATE_NOTES_TABLE = """
            CREATE TABLE notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                category_id INTEGER,
                updated_at INTEGER,
                created_at INTEGER,
                FOREIGN KEY(category_id) REFERENCES categories(id)
            )
        """
    }
}
