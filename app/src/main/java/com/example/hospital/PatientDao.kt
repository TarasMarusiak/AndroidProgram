package com.example.hospital

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PatientDao {
    // Отримати всіх пацієнтів (LiveData автоматично оновлює екран при змінах)
    @Query("SELECT * FROM patients")
    fun getAllPatients(): List<Patient> // Прибери LiveData<...> навколо List

    // Додати нового
    @Insert
    suspend fun insert(patient: Patient)

    // Видалити
    @Delete
    suspend fun delete(patient: Patient)

    // Оновити існуючого
    @Update
    suspend fun update(patient: Patient)
}