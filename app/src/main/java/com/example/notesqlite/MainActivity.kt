package com.example.notesqlite

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesqlite.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: NoteDatabaseHelper
    private lateinit var adapter: NotesAdapter
    private var previousCount: Int = -1 // -1 indica carga inicial (sin animación)

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        db = NoteDatabaseHelper.getInstance(this)

        // Inicializar adapter con callbacks
        adapter = NotesAdapter(
            onItemClick = { note -> Toast.makeText(this, note.title, Toast.LENGTH_SHORT).show() },
            onEdit = { note ->
                // Abrir EditNoteActivity con extras
                val intent = Intent(this, EditNoteActivity::class.java).apply {
                    putExtra("note_id", note.id)
                    putExtra("note_title", note.title)
                    putExtra("note_content", note.content)
                }
                startActivity(intent)
            },
            onDelete = { note ->
                // Mostrar confirmación y eliminar
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.confirm_delete_title))
                    .setMessage(getString(R.string.confirm_delete_message))
                    .setPositiveButton(getString(R.string.delete)) { _, _ ->
                        val rows = db.deleteNoteById(note.id)
                        if (rows > 0) {
                            Toast.makeText(this, "Nota eliminada", Toast.LENGTH_SHORT).show()
                            // refrescar lista
                            val notes = db.getAllNotes()
                            adapter.submitList(notes)
                        } else {
                            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show()
            }
        )

        binding.notesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.notesRecyclerView.adapter = adapter
        // Espacio entre items (ya hay margins en item, pero esto asegura separación en todas las pantallas)
        binding.notesRecyclerView.addItemDecoration(VerticalSpaceItemDecoration(dpToPx(8)))

        // Aplicar window insets para evitar solapamiento con status/navigation bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // padding superior para heading
            binding.notesHeading.setPadding(binding.notesHeading.paddingLeft, sysBars.top + dpToPx(8), binding.notesHeading.paddingRight, binding.notesHeading.paddingBottom)
            // padding inferior para recycler
            binding.notesRecyclerView.setPadding(binding.notesRecyclerView.paddingLeft, binding.notesRecyclerView.paddingTop, binding.notesRecyclerView.paddingRight, sysBars.bottom + dpToPx(16))
            // ajustar margen del FAB usando LayoutParams
            val fab = binding.addNoteBtn
            val params = fab.layoutParams as? ViewGroup.MarginLayoutParams
            params?.let {
                it.bottomMargin = sysBars.bottom + dpToPx(16)
                fab.layoutParams = it
            }
            insets
        }

        binding.addNoteBtn.setOnClickListener {
            val intent = Intent(this, addNoteActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val notes = db.getAllNotes()
        val newCount = notes.size

        // Si previousCount == -1 => carga inicial, no animar
        val shouldAnimateInsert = if (previousCount == -1) false else (newCount > previousCount)

        // Usar commit callback para ejecutar animación después de aplicar la lista
        adapter.submitList(notes) {
            // commit callback
            if (shouldAnimateInsert) {
                try {
                    val controller = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_animation_fall_down)
                    binding.notesRecyclerView.layoutAnimation = controller
                    binding.notesRecyclerView.scheduleLayoutAnimation()
                } catch (e: Exception) {
                    // no bloquear la app si falla la animación
                    e.printStackTrace()
                }
            }
        }

        binding.emptyPlaceholder.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        previousCount = newCount
    }

    // ItemDecoration simple para crear espaciado vertical entre items
    class VerticalSpaceItemDecoration(private val verticalSpaceHeight: Int) : androidx.recyclerview.widget.RecyclerView.ItemDecoration() {
        override fun getItemOffsets(outRect: android.graphics.Rect, view: View, parent: androidx.recyclerview.widget.RecyclerView, state: androidx.recyclerview.widget.RecyclerView.State) {
            val position = parent.getChildAdapterPosition(view)
            if (position != parent.adapter?.itemCount?.minus(1)) {
                outRect.bottom = verticalSpaceHeight
            }
        }
    }
}