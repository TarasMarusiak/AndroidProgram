package com.example.hospital

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "name") var name: String,
    @ColumnInfo(name = "diagnosis") var diagnosis: String = "",
    @ColumnInfo(name = "generalInfo") var generalInfo: String = "",

    // Room не вміє автоматично зберігати списки (MutableList),
    // тому ми додаємо @Ignore, щоб проєкт скомпілювався прямо зараз.
    @Ignore
    var attachedFiles: MutableList<Uri> = mutableListOf()
) {
    // Цей конструктор потрібен Room, щоб він знав, як створювати пацієнта з бази
    constructor(id: Int, name: String, diagnosis: String, generalInfo: String) :
            this(id, name, diagnosis, generalInfo, mutableListOf())
}