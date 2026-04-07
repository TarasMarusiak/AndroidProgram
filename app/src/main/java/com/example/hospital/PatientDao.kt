package com.example.hospital

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PatientDao {

    @Query("SELECT * FROM patients")
    fun getAllPatients(): List<Patient>


    @Insert
    suspend fun insert(patient: Patient)


    @Delete
    suspend fun delete(patient: Patient)


    @Update
    suspend fun update(patient: Patient)
}