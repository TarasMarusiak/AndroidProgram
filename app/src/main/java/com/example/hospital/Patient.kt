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

    @Ignore
    var attachedFiles: MutableList<Uri> = mutableListOf()
) {

    constructor(id: Int, name: String, diagnosis: String, generalInfo: String) :
            this(id, name, diagnosis, generalInfo, mutableListOf())
}