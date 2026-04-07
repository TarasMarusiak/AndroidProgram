package com.example.hospital

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PatientsActivity : AppCompatActivity() {

    // 1. Змінні для бази даних (знаходяться всередині класу)
    private lateinit var db: AppDatabase
    private lateinit var patientDao: PatientDao

    private var tempFileList = mutableListOf<Uri>()
    private val patientsList = mutableListOf<Patient>() // Тепер список порожній, завантажимо з бази
    private lateinit var adapter: PatientAdapter

    // Реєструємо вибір файлів
    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        tempFileList.addAll(uris)
        Toast.makeText(this, "Додано файлів: ${uris.size}", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patients)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Мій профіль"

        findViewById<android.widget.ImageButton>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // 2. Ініціалізуємо базу даних ТУТ (в onCreate)
        db = AppDatabase.getDatabase(this)
        patientDao = db.patientDao()

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewPatients)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAddPatient)

        adapter = PatientAdapter(
            patientList = patientsList,
            onEditClick = { patient, position ->
                showPatientDialog(patient, position)
            },
            onDeleteClick = { position ->
                val patientToDelete = patientsList[position]
                deletePatientFromDb(patientToDelete) // Видаляємо з бази
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // 3. Завантажуємо дані з бази при старті
        loadPatientsFromDb()

        fabAdd.setOnClickListener {
            showPatientDialog(null, null)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // Функція для завантаження пацієнтів
    private fun loadPatientsFromDb() {
        lifecycleScope.launch(Dispatchers.IO) {
            val data = patientDao.getAllPatients()
            withContext(Dispatchers.Main) {
                patientsList.clear()
                patientsList.addAll(data)
                adapter.notifyDataSetChanged()
            }
        }
    }

    private fun showPatientDialog(patient: Patient?, position: Int?) {
        val builder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_patient, null)

        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etDiagnosis = view.findViewById<TextInputEditText>(R.id.etDiagnosis)
        val etGeneralInfo = view.findViewById<TextInputEditText>(R.id.etGeneralInfo)
        val btnAddFile = view.findViewById<Button>(R.id.btnAddFile)
        val tvFilesCount = view.findViewById<TextView>(R.id.tvFilesCount)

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
            filePickerLauncher.launch("*/*")
        }

        builder.setView(view)
            .setTitle(if (patient == null) "Нова карта пацієнта" else "Редагування карти")
            .setPositiveButton("Зберегти") { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isNotEmpty()) {
                    // 4. Логіка збереження в базу
                    lifecycleScope.launch(Dispatchers.IO) {
                        if (patient != null) {
                            // Оновлюємо існуючого
                            patient.name = name
                            patient.diagnosis = etDiagnosis.text.toString()
                            patient.generalInfo = etGeneralInfo.text.toString()
                            patient.attachedFiles = tempFileList.toMutableList()
                            patientDao.update(patient)
                        } else {
                            // Створюємо нового (id ставимо 0, Room сам згенерує правильний)
                            val newPatient = Patient(
                                id = 0,
                                name = name,
                                diagnosis = etDiagnosis.text.toString(),
                                generalInfo = etGeneralInfo.text.toString(),
                                attachedFiles = tempFileList.toMutableList()
                            )
                            patientDao.insert(newPatient)
                        }
                        // Оновлюємо список на екрані
                        loadPatientsFromDb()
                    }
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    // 5. Логіка видалення з бази
    private fun deletePatientFromDb(patient: Patient) {
        AlertDialog.Builder(this)
            .setTitle("Видалення")
            .setMessage("Ви впевнені?")
            .setPositiveButton("Так") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    patientDao.delete(patient)
                    loadPatientsFromDb() // Перезавантажуємо список
                }
            }
            .setNegativeButton("Ні", null)
            .show()
    }
}