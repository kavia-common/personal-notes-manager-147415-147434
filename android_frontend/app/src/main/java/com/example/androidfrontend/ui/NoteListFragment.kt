package com.example.androidfrontend.ui

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidfrontend.R
import com.example.androidfrontend.data.NotesDao
import com.example.androidfrontend.model.Note
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import android.view.inputmethod.EditorInfo
import androidx.navigation.fragment.findNavController
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter for displaying notes in RecyclerView
class NotesAdapter(
    private var notes: List<Note>,
    private val onNoteClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {
    class NoteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.text_note_title)
        val content: TextView = view.findViewById(R.id.text_note_content)
        val updated: TextView = view.findViewById(R.id.text_note_updated)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(v)
    }
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.title.text = note.title
        holder.content.text = note.content.take(100)
        holder.updated.text = android.text.format.DateFormat.format("MMM dd HH:mm", note.updatedAt)
        holder.itemView.setOnClickListener { onNoteClick(note) }
    }
    override fun getItemCount() = notes.size
    fun updateData(newNotes: List<Note>) {
        this.notes = newNotes
        notifyDataSetChanged()
    }
}

/**
 * PUBLIC_INTERFACE
 * Fragment for displaying the list of notes, searching and navigation for creating new notes.
 */
class NoteListFragment : Fragment() {
    private lateinit var notesDao: NotesDao
    private lateinit var adapter: NotesAdapter
    private var categoryId: Long? = null
    private var lastQuery: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_note_list, container, false)
        notesDao = NotesDao(requireContext())
        val recycler = view.findViewById<RecyclerView>(R.id.note_list)
        val searchView = view.findViewById<SearchView>(R.id.search_notes)
        recycler.layoutManager = LinearLayoutManager(context)
        adapter = NotesAdapter(listOf()) { note ->
            findNavController().navigate(
                R.id.action_NoteList_to_EditNote, Bundle().apply {
                    putLong("noteId", note.id)
                }
            )
        }
        recycler.adapter = adapter
        refreshNotes()
        setupSearch(searchView)

        // Attach create floating action button
        activity?.findViewById<FloatingActionButton>(R.id.fab_add_note)?.setOnClickListener {
            findNavController().navigate(
                R.id.action_NoteList_to_EditNote,
                Bundle().apply { putLong("noteId", -1) })
        }
        return view
    }

    private fun refreshNotes() {
        val notes = notesDao.getAllNotes(lastQuery, categoryId)
        adapter.updateData(notes)
        view?.findViewById<TextView>(R.id.no_notes_view)?.visibility =
            if (notes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun setupSearch(searchView: SearchView) {
        searchView.imeOptions = EditorInfo.IME_ACTION_SEARCH
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                lastQuery = query
                refreshNotes()
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                lastQuery = newText
                refreshNotes()
                return true
            }
        })
    }
}
