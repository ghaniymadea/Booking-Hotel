package com.pemula.bookinghotel

import android.graphics.Color
import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.model.Booking
import java.text.NumberFormat
import java.util.Locale

class StatusAdapter(private val list: List<Booking>) :
    RecyclerView.Adapter<StatusAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama     = itemView.findViewById<TextView>(R.id.tvNamaHotel)
        val tvLokasi   = itemView.findViewById<TextView>(R.id.tvLokasi)
        val tvHarga    = itemView.findViewById<TextView>(R.id.tvHarga)
        val tvRating   = itemView.findViewById<TextView>(R.id.tvRating)
        val tvStatus   = itemView.findViewById<TextView>(R.id.tvAvailable)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_status, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        // 🔥 Nama kamar / hotel
        holder.tvNama.text = data.roomName

        // 🔥 Info user + tanggal (digabung karena XML baru tidak ada tvTanggal)
        holder.tvLokasi.text = "👤 ${data.userName} | ${data.bookingDate} - ${data.endDate}"

        // 🔥 Harga
        holder.tvHarga.text = formatHarga(data.price)

        // 🔥 Rating dummy (karena booking tidak punya rating)
        holder.tvRating.text = "4.5"

        // 🔥 Status
        val statusText = when (data.statusId) {
            1 -> "Pending"
            2 -> "Confirmed"
            3 -> "Cancelled"
            else -> "Completed"
        }

        holder.tvStatus.text = statusText

        val warna = when (data.statusId) {
            1 -> "#FF9800" // orange
            2 -> "#4CAF50" // hijau
            3 -> "#F44336" // merah
            else -> "#2196F3" // biru
        }

        holder.tvStatus.setBackgroundColor(Color.parseColor(warna))
        holder.tvStatus.setTextColor(Color.WHITE)
    }

    private fun formatHarga(harga: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }
}