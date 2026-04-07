package com.example.hospital

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivProfilePhoto: ImageView
    private lateinit var etProfileName: TextInputEditText
    private lateinit var etProfileEmail: TextInputEditText
    private lateinit var etProfileDob: TextInputEditText

    // Сучасний спосіб відкрити ГАЛЕРЕЮ
    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { ivProfilePhoto.setImageURI(it) } // Якщо користувач вибрав фото, ставимо його в кружечок
    }

    // Сучасний спосіб відкрити КАМЕРУ (робить прев'ю фотографії)
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap?.let { ivProfilePhoto.setImageBitmap(it) } // Якщо користувач зробив фото, ставимо його
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Мій профіль"

        findViewById<android.widget.ImageButton>(R.id.btnBackProfile).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        ivProfilePhoto = findViewById(R.id.ivProfilePhoto)
        etProfileName = findViewById(R.id.etProfileName)
        etProfileEmail = findViewById(R.id.etProfileEmail)
        etProfileDob = findViewById(R.id.etProfileDob)

        val btnChangePhoto = findViewById<Button>(R.id.btnChangePhoto)
        val btnSaveProfile = findViewById<Button>(R.id.btnSaveProfile)

        // 1. Завантажуємо існуючі дані з тимчасової бази
        val sharedPrefs = getSharedPreferences("HospitalPrefs", Context.MODE_PRIVATE)
        val savedName = sharedPrefs.getString("userName", "")
        val savedSurname = sharedPrefs.getString("userSurname", "")

        etProfileName.setText("$savedName $savedSurname".trim())
        etProfileEmail.setText(sharedPrefs.getString("userEmail", ""))
        etProfileDob.setText(sharedPrefs.getString("userDob", ""))

        // 2. Логіка Календаря (DatePickerDialog)
        etProfileDob.setOnClickListener {
            val calendar = Calendar.getInstance()
            val dpd = DatePickerDialog(this, { _, year, month, day ->
                val date = "$day/${month + 1}/$year"
                etProfileDob.setText(date)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            dpd.show()
        }

        // 3. Вибір джерела для фото (Pop-up меню)
        btnChangePhoto.setOnClickListener {
            val options = arrayOf("Зробити фото (Камера)", "Обрати з Галереї")
            AlertDialog.Builder(this)
                .setTitle("Виберіть джерело")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> cameraLauncher.launch(null)     // Запускаємо камеру
                        1 -> galleryLauncher.launch("image/*") // Запускаємо галерею
                    }
                }
                .show()
        }

        // 4. Збереження нових даних
        btnSaveProfile.setOnClickListener {
            val newFullName = etProfileName.text.toString().trim()
            val newEmail = etProfileEmail.text.toString().trim()
            val newDob = etProfileDob.text.toString().trim()

            if (newFullName.isEmpty() || newEmail.isEmpty() || newDob.isEmpty()) {
                Toast.makeText(this, "Всі поля мають бути заповнені!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Розбиваємо ім'я та прізвище назад (спрощений варіант)
            val parts = newFullName.split(" ", limit = 2)
            val newName = parts.getOrNull(0) ?: ""
            val newSurname = parts.getOrNull(1) ?: ""

            // Зберігаємо зміни
            sharedPrefs.edit().apply {
                putString("userName", newName)
                putString("userSurname", newSurname)
                putString("userEmail", newEmail)
                putString("userDob", newDob)
                apply()
            }

            Toast.makeText(this, "Профіль успішно оновлено!", Toast.LENGTH_SHORT).show()
            finish() // Закриваємо профіль і повертаємось в меню
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}