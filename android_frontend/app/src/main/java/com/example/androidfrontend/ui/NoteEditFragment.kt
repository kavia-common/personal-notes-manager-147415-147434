package com.example.androidfrontend.ui

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.example.androidfrontend.R
import com.example.androidfrontend.data.NotesDao
import com.example.androidfrontend.model.Note
import com.example.androidfrontend.model.Category
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Button
import androidx.navigation.fragment.findNavController
import android.widget.Toast

/**
 * PUBLIC_INTERFACE
 * Fragment for creating or editing a note.
 */
class NoteEditFragment : Fragment() {
    private lateinit var notesDao: NotesDao
    private var noteId: Long = -1L
    private lateinit var categorySpinner: Spinner
    private var categories: List<Category> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_note_edit, container, false)
        notesDao = NotesDao(requireContext())
        categorySpinner = view.findViewById(R.id.category_spinner)
        val inputTitle = view.findViewById<EditText>(R.id.input_title)
        val inputContent = view.findViewById<EditText>(R.id.input_content)
        val btnSave = view.findViewById<Button>(R.id.btn_save)
        val btnDelete = view.findViewById<Button>(R.id.btn_delete)
        noteId = arguments?.getLong("noteId", -1) ?: -1

        // Setup categories
        categories = notesDao.getAllCategories()
        val catNames = categories.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, catNames)
        categorySpinner.adapter = adapter

        if (noteId != -1L) {
            val note = notesDao.getNoteById(noteId)
            if (note != null) {
                inputTitle.setText(note.title)
                inputContent.setText(note.content)
                val selIdx = categories.indexOfFirst { it.id == note.categoryId }
                categorySpinner.setSelection(if (selIdx > -1) selIdx else 0)
            }
        } else {
            btnDelete.visibility = View.GONE
        }

        btnSave.setOnClickListener {
            val title = inputTitle.text.toString()
            val content = inputContent.text.toString()
            val cat = categories.getOrNull(categorySpinner.selectedItemPosition) ?: categories[0]
            if (title.isBlank() || content.isBlank()) {
                Toast.makeText(context, R.string.title, Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (noteId == -1L) {
                notesDao.insertNote(
                    Note(title = title, content = content, categoryId = cat.id)
                )
            } else {
                notesDao.updateNote(
                    Note(id = noteId, title = title, content = content, categoryId = cat.id)
                )
            }
            findNavController().navigateUp()
        }

        btnDelete.setOnClickListener {
            if (noteId != -1L) {
                notesDao.deleteNote(noteId)
                findNavController().navigateUp()
            }
        }

        return view
    }
}
