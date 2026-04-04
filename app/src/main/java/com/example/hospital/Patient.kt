package com.example.hospital

import android.net.Uri

data class Patient(
    val id: Int,
    var name: String,
    var diagnosis: String = "",
    var generalInfo: String = "",
    var attachedFiles: MutableList<Uri> = mutableListOf() // Список посилань на файли
)