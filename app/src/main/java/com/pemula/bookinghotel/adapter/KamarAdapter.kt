package com.pemula.bookinghotel.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.databinding.ItemStatusBinding
import com.pemula.bookinghotel.model.Kamar
import java.text.NumberFormat
import java.util.Locale

class KamarAdapter(
    private val roleId: Int,
    private val onKamarClick: (Kamar) -> Unit
) : ListAdapter<Kamar, KamarAdapter.KamarViewHolder>(KamarDiffCallback()) {

    companion object {
        const val ROLE_ADMIN = 1
        const val ROLE_USER = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KamarViewHolder {
        val binding = ItemStatusBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KamarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KamarViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class KamarViewHolder(
        private val binding: ItemStatusBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(kamar: Kamar) {
            binding.apply {

                // 🔥 RESET
                root.setOnClickListener(null)
                cardKamar.setOnClickListener(null)
                btnPesan.setOnClickListener(null)
                btnPesan.isEnabled = true
                btnPesan.alpha = 1f
                cardKamar.alpha = 1f

                // 🔹 DATA — disesuaikan field API
                tvNamaHotel.text = kamar.name               // ✅ namaHotel → name
                tvLokasi.text = "🏷️ Type ID: ${kamar.typeId}" // ✅ lokasi → typeId
                tvTotal.text = formatHarga(kamar.pricePerNight) // ✅ harga → pricePerNight

                tvTanggal.text = if (roleId == ROLE_ADMIN) {
                    "Mode Admin"
                } else {
                    "Klik untuk booking"
                }

                // 🔹 STATUS — API tidak ada field tersedia
                // Semua kamar dianggap tersedia dari API
                setBadge(tvStatus, "Tersedia", 0xFF4CAF50.toInt())

                // 🔥 CLICK
                val clickAction = { onKamarClick(kamar) }
                root.setOnClickListener { clickAction() }
                cardKamar.setOnClickListener { clickAction() }

                // 🔥 BUTTON
                btnPesan.text = if (roleId == ROLE_ADMIN) "Ubah" else "Pesan"
                btnPesan.setOnClickListener { clickAction() }
            }
        }

        private fun setBadge(tv: TextView, label: String, color: Int) {
            tv.text = label
            tv.setTextColor(0xFFFFFFFF.toInt())
            tv.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 50f
                setColor(color)
            }
            tv.setPadding(24, 8, 24, 8)
        }

        private fun formatHarga(harga: Int): String {
            val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            return "${format.format(harga)}/malam"
        }
    }

    class KamarDiffCallback : DiffUtil.ItemCallback<Kamar>() {
        override fun areItemsTheSame(oldItem: Kamar, newItem: Kamar) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Kamar, newItem: Kamar) =
            oldItem == newItem
    }
}