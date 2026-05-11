package com.pemula.bookinghotel.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.*
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.databinding.ItemStatusBinding
import com.pemula.bookinghotel.model.Kamar
import java.text.NumberFormat
import java.util.*

class KamarAdapterUser(
    private val onClick: (Kamar) -> Unit
) : ListAdapter<Kamar, KamarAdapterUser.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStatusBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // ✅ Posisi dikirim langsung dari sini, tidak pakai bindingAdapterPosition
        holder.bind(getItem(position), position)
    }

    inner class ViewHolder(
        private val binding: ItemStatusBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(kamar: Kamar, position: Int) {
            binding.apply {

                tvNamaHotel.text = kamar.name ?: "-"
                tvLokasi.text    = getTypeName(kamar.typeId)
                tvHarga.text     = formatHarga(kamar.pricePerNight)
                tvRating.text    = "4.5"
                tvAvailable.text = "Room"

                val imageRes = when (kamar.typeId) {
                    1 -> R.drawable.standar
                    2 -> R.drawable.standartwinbed
                    3 -> R.drawable.deluxe
                    4 -> R.drawable.deluxetwinbed
                    else -> R.drawable.ic_launcher_background
                }
                imgHotel.setImageResource(imageRes)

                // ✅ Pakai parameter position, bukan bindingAdapterPosition
                root.setOnClickListener {
                    onClick(kamar)
                }
            }
        }
    }

    private fun formatHarga(harga: Int): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }

    private fun getTypeName(typeId: Int): String {
        return when (typeId) {
            1 -> "Standar Room"
            2 -> "Standar Twin Bed Room"
            3 -> "Deluxe Room"
            4 -> "Deluxe Twin Bed Room"
            else -> "Standard Room"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Kamar>() {
        override fun areItemsTheSame(oldItem: Kamar, newItem: Kamar) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Kamar, newItem: Kamar) =
            oldItem == newItem
    }
}