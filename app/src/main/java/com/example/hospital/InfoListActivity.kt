package com.example.hospital

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InfoListActivity : AppCompatActivity() {

    private lateinit var adapter: DoctorAdapter
    private var doctorsList = mutableListOf<Doctor>()
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info_list)

        // Налаштування стрілочки назад (системної)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Довідник лікарів"

        // Налаштування твоєї кастомної кнопки назад
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        db = AppDatabase.getDatabase(this)

        // Ініціалізація адаптера з обробкою кліків
        adapter = DoctorAdapter(doctorsList,
            onItemClick = { doctor ->
                showDoctorDialog(doctor) // Редагування при звичайному кліку
            },
            onItemLongClick = { doctor ->
                showDeleteConfirmation(doctor) // Видалення при довгому кліку
            }
        )

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewDoctors)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // 1. Завантажуємо дані з бази при відкритті
        loadDoctors()

        // 2. Кнопка додавання нового лікаря
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddDoctor)
        fabAdd.setOnClickListener {
            showDoctorDialog(null) // Передаємо null, щоб відкрити чисте вікно "Додати"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun loadDoctors() {
        lifecycleScope.launch(Dispatchers.IO) {
            val data = db.doctorDao().getAllDoctors()
            withContext(Dispatchers.Main) {
                doctorsList.clear()
                doctorsList.addAll(data)
                adapter.notifyDataSetChanged()
            }
        }
    }

    // Універсальна функція для Додавання та Редагування
    private fun showDoctorDialog(doctor: Doctor?) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(if (doctor == null) "Додати лікаря" else "Редагувати дані")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(60, 40, 60, 0)

        // Функція для створення підписів (label) над полями
        fun createLabel(text: String) = TextView(this).apply {
            this.text = text
            this.textSize = 12f // Коригування розміру шрифту
            this.setPadding(10, 20, 0, 0)
            this.setTextColor(android.graphics.Color.GRAY)
        }

        // Поле ПІБ
        layout.addView(createLabel("ПІБ лікаря:"))
        val etName = EditText(this).apply {
            setText(doctor?.name)
            hint = "Введіть прізвище та ім'я"
        }
        layout.addView(etName)

        // Поле Спеціалізація
        layout.addView(createLabel("Спеціалізація:"))
        val etSpec = EditText(this).apply {
            setText(doctor?.specialization)
            hint = "Наприклад: Терапевт"
        }
        layout.addView(etSpec)

        // Поле Кабінет
        layout.addView(createLabel("Номер кабінету:"))
        val etCab = EditText(this).apply {
            setText(doctor?.cabinet)
            hint = "Наприклад: 304"
        }
        layout.addView(etCab)

        builder.setView(layout)

        builder.setPositiveButton("Зберегти") { _, _ ->
            val name = etName.text.toString()
            val spec = etSpec.text.toString()
            val cab = etCab.text.toString()

            if (name.isNotEmpty()) {
                lifecycleScope.launch(Dispatchers.IO) {
                    if (doctor == null) {
                        // Додаємо нового
                        val newDoctor = Doctor(name = name, specialization = spec, cabinet = cab)
                        db.doctorDao().insert(newDoctor)
                    } else {
                        // Оновлюємо існуючого
                        doctor.name = name
                        doctor.specialization = spec
                        doctor.cabinet = cab
                        db.doctorDao().update(doctor)
                    }
                    // Оновлюємо список на екрані
                    withContext(Dispatchers.Main) { loadDoctors() }
                }
            }
        }
        builder.setNegativeButton("Скасувати", null)
        builder.show()
    }

    // Функція підтвердження видалення
    private fun showDeleteConfirmation(doctor: Doctor) {
        AlertDialog.Builder(this)
            .setTitle("Видалення")
            .setMessage("Видалити лікаря ${doctor.name} із системи?")
            .setPositiveButton("Так, видалити") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    db.doctorDao().delete(doctor)
                    withContext(Dispatchers.Main) { loadDoctors() }
                }
            }
            .setNegativeButton("Ні", null)
            .show()
    }
}