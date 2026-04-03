package com.example.hospital

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val btnList1 = findViewById<Button>(R.id.btnList1)
        val btnList2 = findViewById<Button>(R.id.btnList2)
        val btnProfile = findViewById<Button>(R.id.btnProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val sharedPreferences = getSharedPreferences("HospitalPrefs", Context.MODE_PRIVATE)
        val userName = sharedPreferences.getString("userName", "")
        val userSurname = sharedPreferences.getString("userSurname", "")


        if (!userName.isNullOrEmpty() || !userSurname.isNullOrEmpty()) {
            tvGreeting.text = "Привіт, $userName $userSurname!"
        }

        btnList1.setOnClickListener {
            Toast.makeText(this, "Відкриється Список 1 (Редагування)", Toast.LENGTH_SHORT).show()
        }

        btnList2.setOnClickListener {
            Toast.makeText(this, "Відкриється Список 2 (Інформаційний)", Toast.LENGTH_SHORT).show()
        }

        btnProfile.setOnClickListener {
            Toast.makeText(this, "Відкриється Профіль", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {

            sharedPreferences.edit().putBoolean("isAuthorized", false).apply()

            Toast.makeText(this, "Ви вийшли з акаунта", Toast.LENGTH_SHORT).show()


            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)gi

            finish()
        }
    }
}