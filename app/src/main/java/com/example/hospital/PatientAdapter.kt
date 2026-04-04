package com.example.hospital

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PatientAdapter(
    private val patientList: MutableList<Patient>,
    private val onEditClick: (Patient, Int) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientViewHolder>() {

    class PatientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPatientName: TextView = itemView.findViewById(R.id.tvPatientName)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_patient, parent, false)
        return PatientViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patientList[position]
        holder.tvPatientName.text = patient.name

        // Клік по кнопці видалення
        holder.btnDelete.setOnClickListener {
            onDeleteClick(position)
        }

        // Клік по всьому рядку для редагування
        holder.itemView.setOnClickListener {
            onEditClick(patient, position)
        }
    }

    override fun getItemCount(): Int {
        return patientList.size
    }
}