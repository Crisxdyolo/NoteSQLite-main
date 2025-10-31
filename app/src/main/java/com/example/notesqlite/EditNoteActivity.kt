package com.example.notesqlite

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notesqlite.databinding.ActivityEditNoteBinding

class EditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditNoteBinding
    private lateinit var db: NoteDatabaseHelper
    private var noteId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilitar edge-to-edge antes de setContentView
        enableEdgeToEdge()

        // Inicializar view binding
        binding = ActivityEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar DB
        db = NoteDatabaseHelper.getInstance(this)

        // Leer extras (si vienen)
        noteId = intent.getIntExtra("note_id", -1)
        val title = intent.getStringExtra("note_title") ?: ""
        val content = intent.getStringExtra("note_content") ?: ""

        // Rellenar campos
        binding.editTitle.setText(title)
        // Si tu layout tiene un campo para contenido, lo rellenamos también
        try {
            binding.editContent.setText(content)
        } catch (_: Exception) {
            // Si no existe editContent, ignoramos para evitar crash en layouts distintos
        }

        // Ajustar insets para que la cabecera no quede tapada
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // añadir padding top dinámico
            binding.root.setPadding(
                binding.root.paddingLeft,
                sysBars.top + dpToPx(),
                binding.root.paddingRight,
                binding.root.paddingBottom
            )
            insets
        }

        // Listener para el botón de guardar/actualizar
        // Intento usar un botón llamado saveButton; si el layout tiene otro id, ajústalo.
        binding.saveEditButton.setOnClickListener {
            val newTitle = binding.editTitle.text.toString().trim()
            val newContent = try { binding.editContent.text.toString().trim() } catch (_: Exception) { "" }

            if (newTitle.isEmpty() && newContent.isEmpty()) {
                Toast.makeText(this, "Please enter title or content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(noteId, newTitle, newContent)
            val rows = db.updateNote(note)
            if (rows > 0) {
                Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error updating note", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Utilidad para convertir dp a px
    private fun dpToPx(dp: Int = 8): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
