package com.example.notes

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private data class Note(val id: Long, val title: String, val text: String)

    private val notes = listOf(
        Note(1, "Список покупок", "Молоко, хлеб, сыр, яблоки"),
        Note(2, "Идеи для проекта", "Приложение для заметок с поддержкой deep links"),
        Note(3, "Пароль от роутера", "Логин: admin, пароль: 12345678"),
        Note(4, "Расписание тренировок", "Пн — спина, Ср — ноги, Пт — грудь"),
        Note(5, "Список книг", "«Чистый код», «Совершенный код»")
    )

    private lateinit var notesList: ListView
    private lateinit var noteTitle: TextView
    private lateinit var noteText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        notesList = findViewById(R.id.notes_list)
        noteTitle = findViewById(R.id.note_title)
        noteText = findViewById(R.id.note_text)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        notesList.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            notes.map { "${it.id}. ${it.title}" }
        )
        notesList.setOnItemClickListener { _, _, position, _ ->
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("notesapp://note/${notes[position].id}"))
            )
        }

        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        when (data.host) {
            "notes" -> showList()
            "note" -> {
                val id = data.lastPathSegment?.toLongOrNull()
                when {
                    id == null -> showError("Некорректная ссылка")
                    else -> {
                        val note = notes.firstOrNull { it.id == id }
                        if (note == null) {
                            showError("Заметка не найдена")
                        } else {
                            showNote(note)
                        }
                    }
                }
            }
            else -> showList()
        }
    }

    private fun showList() {
        notesList.visibility = View.VISIBLE
        noteTitle.visibility = View.GONE
        noteText.visibility = View.GONE
    }

    private fun showNote(note: Note) {
        notesList.visibility = View.GONE
        noteTitle.visibility = View.VISIBLE
        noteText.visibility = View.VISIBLE
        noteTitle.text = note.title
        noteText.text = note.text
    }

    private fun showError(message: String) {
        notesList.visibility = View.GONE
        noteTitle.visibility = View.VISIBLE
        noteText.visibility = View.VISIBLE
        noteTitle.text = message
        noteText.text = "Проверьте ссылку и попробуйте ещё раз."
    }
}