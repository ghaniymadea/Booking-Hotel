package com.pemula.bookinghotel.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.databinding.ItemStatusBinding
import com.pemula.bookinghotel.model.Kamar
import java.text.NumberFormat
import java.util.*

class KamarAdapterAdmin(
    private val list: List<Kamar>,
    private val onEdit: (Kamar) -> Unit
) : RecyclerView.Adapter<KamarAdapterAdmin.ViewHolder>() {

    inner class ViewHolder(val binding: ItemStatusBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStatusBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.binding.apply {

            // 🔥 Nama Hotel
            tvNamaHotel.text = data.name

            // 🔥 Type kamar
            tvLokasi.text = "Type: ${data.typeId}"

            // 🔥 Harga
            tvHarga.text = formatHarga(data.pricePerNight)

            // 🔥 Rating (sementara, kalau belum ada di model)
            tvRating.text = "4.5"

            // 🔥 Status (static saja biar tidak error)
            tvAvailable.text = "Room"

            // 🔥 Klik untuk edit
            root.setOnClickListener {
                onEdit(data)
            }
        }
    }

    private fun formatHarga(harga: Int): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }
}