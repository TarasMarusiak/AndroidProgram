package com.example.hospital

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Тут ми кажемо, які таблиці будуть у базі: Patient та Doctor
@Database(entities = [Patient::class, Doctor::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun patientDao(): PatientDao
    abstract fun doctorDao(): DoctorDao // Це для твого нового списку лікарів

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Функція, яка створює або видає вже готову базу
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hospital_database" // Назва файлу на телефоні
                )
                    .fallbackToDestructiveMigration() // Якщо змінимо структуру, стара затреться (зручно при розробці)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}