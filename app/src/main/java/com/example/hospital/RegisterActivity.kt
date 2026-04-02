package com.example.hospital

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class RegisterActivity : AppCompatActivity() {

    private var selectedDateOfBirth: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Виправлено назву макету
        setContentView(R.layout.register_activity)

        val etName = findViewById<EditText>(R.id.etName)
        val etSurname = findViewById<EditText>(R.id.etSurname)
        val tvDateOfBirth = findViewById<TextView>(R.id.tvDateOfBirth)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etRepeatPassword = findViewById<EditText>(R.id.etRepeatPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        // Вибір дати народження (DatePicker)
        tvDateOfBirth.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                selectedDateOfBirth = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                tvDateOfBirth.text = selectedDateOfBirth
            }, year, month, day)
            datePickerDialog.show()
        }

        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val surname = etSurname.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val repeatPassword = etRepeatPassword.text.toString().trim()

            // Валідація (Перевірки)
            if (name.isEmpty() || surname.isEmpty() || selectedDateOfBirth.isEmpty() ||
                email.isEmpty() || login.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
                Toast.makeText(this, "Усі поля повинні бути заповнені!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!email.contains("@") || !email.contains(".")) {
                Toast.makeText(this, "Неправильний формат Email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Пароль має містити щонайменше 6 символів!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != repeatPassword) {
                Toast.makeText(this, "Паролі не співпадають!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Збереження в SharedPreferences
            val sharedPreferences = getSharedPreferences("HospitalPrefs", MODE_PRIVATE)
            val editor = sharedPreferences.edit()

            editor.putString("userName", name)
            editor.putString("userSurname", surname)
            editor.putString("userDob", selectedDateOfBirth)
            editor.putString("userEmail", email)
            editor.putString("userLogin", login)
            editor.putString("userPassword", password)
            editor.apply()

            Toast.makeText(this, "Реєстрація успішна!", Toast.LENGTH_SHORT).show()
            finish() // Повертаємось на екран логіну
        }
    }
}