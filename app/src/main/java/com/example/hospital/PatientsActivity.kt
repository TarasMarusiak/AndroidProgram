package com.example.hospital

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class PatientsActivity : AppCompatActivity() {

    private var tempFileList = mutableListOf<Uri>()

    // Реєструємо вибір файлів
    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        tempFileList.addAll(uris)
        // Тут можна додати логіку оновлення тексту в діалозі, якщо він відкритий
        Toast.makeText(this, "Додано файлів: ${uris.size}", Toast.LENGTH_SHORT).show()
    }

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

    // Діалогове вікно для Додавання/Редагування (використовуємо покращену версію)
    private fun showPatientDialog(patient: Patient?, position: Int?) {
        val builder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_patient, null)

        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etDiagnosis = view.findViewById<TextInputEditText>(R.id.etDiagnosis)
        val etGeneralInfo = view.findViewById<TextInputEditText>(R.id.etGeneralInfo)
        val btnAddFile = view.findViewById<Button>(R.id.btnAddFile)
        val tvFilesCount = view.findViewById<TextView>(R.id.tvFilesCount)

        // Якщо редагуємо — заповнюємо дані
        patient?.let {
            etName.setText(it.name)
            etDiagnosis.setText(it.diagnosis)
            etGeneralInfo.setText(it.generalInfo)
            tempFileList = it.attachedFiles.toMutableList()
            tvFilesCount.text = "Прикріплено файлів: ${tempFileList.size}"
        } ?: run {
            tempFileList = mutableListOf()
            tvFilesCount.text = "Файли не вибрано"
        }

        btnAddFile.setOnClickListener {
            // Запускаємо вибір будь-яких файлів (PDF, документи, фото)
            filePickerLauncher.launch("*/*")
        }

        builder.setView(view)
            .setTitle(if (patient == null) "Нова карта пацієнта" else "Редагування карти")
            .setPositiveButton("Зберегти") { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isNotEmpty()) {
                    if (patient != null && position != null) {
                        // Оновлюємо існуючого
                        patient.name = name
                        patient.diagnosis = etDiagnosis.text.toString()
                        patient.generalInfo = etGeneralInfo.text.toString()
                        patient.attachedFiles = tempFileList.toMutableList()
                        adapter.notifyItemChanged(position)
                        Toast.makeText(this, "Оновлено!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Створюємо нового
                        val newPatient = Patient(
                            id = currentId++,
                            name = name,
                            diagnosis = etDiagnosis.text.toString(),
                            generalInfo = etGeneralInfo.text.toString(),
                            attachedFiles = tempFileList.toMutableList()
                        )
                        patientsList.add(newPatient)
                        adapter.notifyItemInserted(patientsList.size - 1)
                        Toast.makeText(this, "Додано!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Ім'я не може бути порожнім!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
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
