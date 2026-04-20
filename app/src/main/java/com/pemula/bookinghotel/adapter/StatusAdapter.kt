package com.pemula.bookinghotel

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

class StatusAdapter(private val list: ArrayList<JSONObject>) :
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

        holder.tvNama.text    = data.optString("namaHotel", "-")
        holder.tvLokasi.text  = data.optString("lokasi",    "-")
        holder.tvTanggal.text = data.optString("tanggal",   "-")
        holder.tvTotal.text   = data.optString("total",     "-")

        val status = data.optString("status", "")
        holder.tvStatus.text = status

        // ✅ Warna status pakai resource warna, bukan hardcode
        val warna = when (status) {
            "Telah Dibooking" -> android.graphics.Color.parseColor("#4CAF50") // hijau
            "Dibatalkan"      -> android.graphics.Color.parseColor("#F44336") // merah
            else              -> android.graphics.Color.parseColor("#FF9800") // oranye
        }
        holder.tvStatus.setTextColor(warna)
    }
}