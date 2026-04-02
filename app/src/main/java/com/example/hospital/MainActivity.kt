package com.example.hospital

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Використовуємо SharedPreferences
        val sharedPreferences = getSharedPreferences("HospitalPrefs", MODE_PRIVATE)
        val isAuthorized = sharedPreferences.getBoolean("isAuthorized", false)

        // Перевірка статусу авторизації
        if (isAuthorized) {
            // Якщо true -> одразу відкриваємо Activity Menu
            startActivity(Intent(this, MenuActivity::class.java))
        } else {
            // Якщо false -> відкриваємо екран авторизації
            startActivity(Intent(this, LoginActivity::class.java))
        }

        // Закриваємо MainActivity, щоб користувач не міг повернутися сюди кнопкою "Назад"
        finish()
    }
}