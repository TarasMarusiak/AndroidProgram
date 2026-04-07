package com.example.hospital

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val sharedPreferences = getSharedPreferences("HospitalPrefs", MODE_PRIVATE)
        val isAuthorized = sharedPreferences.getBoolean("isAuthorized", false)


        if (isAuthorized) {
            startActivity(Intent(this, MenuActivity::class.java))
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish()
    }
}