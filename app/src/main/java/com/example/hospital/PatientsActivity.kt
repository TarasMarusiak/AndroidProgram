package com.example.hospital

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class PatientsActivity : AppCompatActivity() {

    // Створюємо початковий список з 10 пацієнтів
    private val patientsList = mutableListOf(
        Patient(1, "Олександр Петренко"),
        Patient(2, "Марія Іванова"),
        Patient(3, "Василь Симоненко"),
        Patient(4, "Олена Коваленко"),
        Patient(5, "Андрій Шевченко"),
        Patient(6, "Наталія Лисенко"),
        Patient(7, "Сергій Мельник"),
        Patient(8, "Ірина Ткаченко"),
        Patient(9, "Дмитро Бойко"),
        Patient(10, "Вікторія Кравченко")
    )

    private lateinit var adapter: PatientAdapter
    private var currentId = 11 // Для нових пацієнтів

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patients)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewPatients)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddPatient)

        // Налаштування адаптера
        adapter = PatientAdapter(
            patientList = patientsList,
            onEditClick = { patient, position ->
                showPatientDialog(patient, position) // Виклик вікна редагування
            },
            onDeleteClick = { position ->
                deletePatient(position) // Виклик видалення
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Кнопка "+"
        fabAdd.setOnClickListener {
            showPatientDialog(null, null) // null означає додавання нового
        }
    }

    // Діалогове вікно для Додавання/Редагування
    private fun showPatientDialog(patientToEdit: Patient?, position: Int?) {
        val builder = AlertDialog.Builder(this)
        val input = EditText(this)

        if (patientToEdit != null) {
            builder.setTitle("Редагувати пацієнта")
            input.setText(patientToEdit.name)
        } else {
            builder.setTitle("Новий пацієнт")
            input.hint = "Введіть ПІБ"
        }

        builder.setView(input)

        builder.setPositiveButton("Зберегти") { _, _ ->
            val newName = input.text.toString().trim()
            if (newName.isNotEmpty()) {
                if (patientToEdit != null && position != null) {
                    // Редагування існуючого
                    patientsList[position].name = newName
                    adapter.notifyItemChanged(position)
                    Toast.makeText(this, "Оновлено!", Toast.LENGTH_SHORT).show()
                } else {
                    // Додавання нового
                    val newPatient = Patient(currentId++, newName)
                    patientsList.add(newPatient)
                    adapter.notifyItemInserted(patientsList.size - 1)
                    Toast.makeText(this, "Додано!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Ім'я не може бути пустим!", Toast.LENGTH_SHORT).show()
            }
        }

        builder.setNegativeButton("Скасувати") { dialog, _ -> dialog.cancel() }
        builder.show()
    }

    // Логіка видалення
    private fun deletePatient(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Видалення")
            .setMessage("Ви впевнені, що хочете видалити цього пацієнта?")
            .setPositiveButton("Так") { _, _ ->
                patientsList.removeAt(position)
                adapter.notifyItemRemoved(position)
                // Оновлюємо позиції елементів нижче, щоб не було збоїв
                adapter.notifyItemRangeChanged(position, patientsList.size)
                Toast.makeText(this, "Видалено!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Ні", null)
            .show()
    }
}