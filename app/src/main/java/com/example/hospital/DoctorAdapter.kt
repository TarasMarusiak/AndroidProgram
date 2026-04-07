package com.example.hospital

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DoctorAdapter(
    private val doctorList: List<Doctor>,
    private val onItemClick: (Doctor) -> Unit,
    private val onItemLongClick: (Doctor) -> Unit
) : RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder>() {

    class DoctorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvDoctorName)

        // Змінюємо tvDoctorInfo на tvDoctorSpecialty, щоб збігалося з XML
        val tvInfo: TextView = view.findViewById(R.id.tvDoctorSpecialty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_doctor, parent, false)
        return DoctorViewHolder(view)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        val doctor = doctorList[position]
        holder.tvName.text = doctor.name
        holder.tvInfo.text = "${doctor.specialization} • Каб. ${doctor.cabinet}"

        holder.itemView.setOnClickListener { onItemClick(doctor) }
        // Обробка довгого натискання для видалення
        holder.itemView.setOnLongClickListener {
            onItemLongClick(doctor) // Нам треба додати цей аргумент у конструктор адаптера
            true
        }
    }

    override fun getItemCount() = doctorList.size
}