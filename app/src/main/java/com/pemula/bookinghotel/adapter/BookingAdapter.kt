package com.pemula.bookinghotel.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.model.Booking

class BookingAdapter(
    private val list: MutableList<Booking>,
    private val onAcc: (Booking) -> Unit,
    private val onReject: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvId)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnAcc: Button = view.findViewById(R.id.btnAcc)
        val btnReject: Button = view.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking_admin, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.tvId.text = "Booking ID: ${data.id}"
        holder.tvName.text = "Nama: ${data.userName}"

        // statusId: 1=Pending, 2=Confirmed, 3=Cancelled
        val statusText = when (data.statusId) {
            1 -> "PENDING"
            2 -> "CONFIRMED"
            3 -> "CANCELLED"
            else -> "COMPLETED"
        }

        holder.tvStatus.text = statusText

        when (data.statusId) {
            1 -> holder.tvStatus.setTextColor(0xFFFF9800.toInt()) // Pending - orange
            2 -> holder.tvStatus.setTextColor(0xFF4CAF50.toInt()) // Confirmed - green
            3 -> holder.tvStatus.setTextColor(0xFFF44336.toInt()) // Cancelled - red
            else -> holder.tvStatus.setTextColor(0xFF000000.toInt())
        }

        // Tampilkan tombol hanya kalau PENDING
        if (data.statusId == 1) {
            holder.btnAcc.visibility = View.VISIBLE
            holder.btnReject.visibility = View.VISIBLE
        } else {
            holder.btnAcc.visibility = View.GONE
            holder.btnReject.visibility = View.GONE
        }

        holder.btnAcc.setOnClickListener { onAcc(data) }
        holder.btnReject.setOnClickListener { onReject(data) }
    }

    fun updateList(newList: List<Booking>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}