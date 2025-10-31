package com.example.notesqlite

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.notesqlite.databinding.ActivityAddNoteBinding
import androidx.core.widget.addTextChangedListener

class addNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding
    private lateinit var db : NoteDatabaseHelper
    private var isDirty = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = NoteDatabaseHelper.getInstance(this)

        // Aplicar insets a la raíz de la actividad de forma segura
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.noteTitleEdt.addTextChangedListener { isDirty = true }
        binding.contentEditText.addTextChangedListener { isDirty = true }

        binding.saveButton.setOnClickListener {
            val title = binding.noteTitleEdt.text.toString().trim()
            val content = binding.contentEditText.text.toString().trim()

            if(title.isEmpty()){
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(0, title, content)
            val rowId = db.insertNote(note)
            if(rowId != -1L){
                Toast.makeText(this,"Note Saved (id=$rowId)", Toast.LENGTH_SHORT).show()
                isDirty = false
                finish()
            } else {
                Toast.makeText(this,"Error saving note", Toast.LENGTH_SHORT).show()
            }
        }
    }

}