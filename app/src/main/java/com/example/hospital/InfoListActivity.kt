package com.example.hospital

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InfoListActivity : AppCompatActivity() {

    // Статична база даних лікарів (тільки для читання)
    private val doctorsList = listOf(
        Doctor("Довженко О.П.", "Терапевт", "101", "Графік: Пн-Пт 08:00 - 14:00.\nДосвід роботи: 15 років.\nКваліфікація: Вища категорія."),
        Doctor("Коваленко М.В.", "Хірург", "205", "Графік: Вт, Чт, Сб 09:00 - 18:00.\nПриймає тільки за попереднім записом.\nДосвід: 10 років."),
        Doctor("Іванова Н.І.", "Педіатр", "112", "Графік: Пн-Пт 10:00 - 16:00.\nКабінет здорової дитини.\nДосвід: 8 років."),
        Doctor("Шевчук А.С.", "Кардіолог", "302", "Графік: Ср-Пт 08:00 - 15:00.\nПроводить ЕКГ в кабінеті.\nДосвід: 20 років."),
        Doctor("Бондар В.О.", "Офтальмолог", "215", "Графік: Пн-Ср 09:00 - 15:00.\nАпаратне лікування зору.\nДосвід: 12 років.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info_list)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewDoctors)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Налаштовуємо адаптер і передаємо функцію для виклику Pop-up вікна
        val adapter = DoctorAdapter(doctorsList) { selectedDoctor ->
            showDoctorDetails(selectedDoctor)
        }
        recyclerView.adapter = adapter
    }

    // Той самий Pop-up (AlertDialog) з 2-ї частини Етапу 4
    private fun showDoctorDetails(doctor: Doctor) {
        AlertDialog.Builder(this)
            .setTitle(doctor.name)
            .setMessage("Спеціальність: ${doctor.specialty}\nКабінет: ${doctor.room}\n\n${doctor.scheduleAndInfo}")
            .setPositiveButton("Зрозуміло") { dialog, _ ->
                dialog.dismiss() // Просто закриваємо вікно
            }
            .show()
    }
}