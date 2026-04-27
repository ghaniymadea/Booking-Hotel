package com.pemula.bookinghotel

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.model.Booking
import java.text.NumberFormat
import java.util.Locale

class StatusAdapter(private val list: List<Booking>) :
    RecyclerView.Adapter<StatusAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama    = itemView.findViewById<TextView>(R.id.tvNamaHotel)
        val tvLokasi  = itemView.findViewById<TextView>(R.id.tvLokasi)
        val tvTanggal = itemView.findViewById<TextView>(R.id.tvTanggal)
        val tvTotal   = itemView.findViewById<TextView>(R.id.tvTotal)
        val tvStatus  = itemView.findViewById<TextView>(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_status, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.tvNama.text    = data.roomName
        holder.tvLokasi.text  = "👤 ${data.userName}"
        holder.tvTanggal.text = "${data.bookingDate} s/d ${data.endDate}"
        holder.tvTotal.text   = formatHarga(data.price)

        val statusText = when (data.statusId) {
            1 -> "PENDING"
            2 -> "CONFIRMED"
            3 -> "CANCELLED"
            else -> "COMPLETED"
        }

        holder.tvStatus.text = statusText

        val warna = when (data.statusId) {
            1 -> android.graphics.Color.parseColor("#FF9800") // orange
            2 -> android.graphics.Color.parseColor("#4CAF50") // hijau
            3 -> android.graphics.Color.parseColor("#F44336") // merah
            else -> android.graphics.Color.parseColor("#2196F3") // biru
        }
        holder.tvStatus.setTextColor(warna)
    }

    private fun formatHarga(harga: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return format.format(harga)
    }
}