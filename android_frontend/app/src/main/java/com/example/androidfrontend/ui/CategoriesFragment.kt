package com.example.androidfrontend.ui

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.example.androidfrontend.R
import com.example.androidfrontend.data.NotesDao
import com.example.androidfrontend.model.Category
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

// Adapter for categories
class CategoriesAdapter(
    private var categories: List<Category>,
    private val onDelete: (Category) -> Unit
) : RecyclerView.Adapter<CategoriesAdapter.CategoryViewHolder>() {
    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.text_category_name)
        val btnDelete: Button = view.findViewById(R.id.btn_delete_category)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(v)
    }
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.name.text = category.name
        holder.btnDelete.setOnClickListener { onDelete(category) }
        // Protect Uncategorized
        if (category.id == 1L) holder.btnDelete.visibility = View.GONE else holder.btnDelete.visibility = View.VISIBLE
    }
    override fun getItemCount() = categories.size
    fun updateData(newCategories: List<Category>) {
        this.categories = newCategories
        notifyDataSetChanged()
    }
}

/**
 * PUBLIC_INTERFACE
 * Fragment for listing and managing categories.
 */
class CategoriesFragment : Fragment() {
    private lateinit var notesDao: NotesDao
    private lateinit var adapter: CategoriesAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_categories, container, false)
        notesDao = NotesDao(requireContext())
        val recycler = view.findViewById<RecyclerView>(R.id.category_list)
        recycler.layoutManager = LinearLayoutManager(context)
        adapter = CategoriesAdapter(listOf()) { category ->
            if (category.id != 1L) {
                notesDao.deleteCategory(category.id)
                refreshCategories()
            } else Toast.makeText(context, R.string.uncategorized, Toast.LENGTH_SHORT).show()
        }
        recycler.adapter = adapter

        // Add input to add category
        val input = EditText(context)
        input.hint = getString(R.string.category)
        input.setSingleLine()

        val btnAdd = Button(context)
        btnAdd.text = getString(R.string.add_note)
        btnAdd.setBackgroundColor(resources.getColor(R.color.colorAccent))
        btnAdd.setTextColor(resources.getColor(R.color.black))
        btnAdd.setOnClickListener {
            if (input.text.isNotBlank())
            {
                notesDao.insertCategory(input.text.toString())
                input.text.clear()
                refreshCategories()
            }
        }

        // Add the widgets to view (and layout properly)
        val containerLayout = recycler.parent as ViewGroup
        containerLayout.addView(input, 0)
        containerLayout.addView(btnAdd, 1)

        refreshCategories()
        return view
    }

    private fun refreshCategories() {
        adapter.updateData(notesDao.getAllCategories())
    }
}
