package com.pemula.bookinghotel.fragment

import android.content.Context
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.StatusAdapter
import org.json.JSONArray

class FragmentStatus : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_status, container, false)
    }

    // ✅ Pakai onResume agar data selalu fresh saat tab dibuka
    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        val view = view ?: return

        val recycler  = view.findViewById<RecyclerView>(R.id.recyclerStatus)
        val tvKosong  = view.findViewById<TextView>(R.id.tvKosong)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        val sharedPref = requireActivity()
            .getSharedPreferences("BOOKING", Context.MODE_PRIVATE)

        val jsonArray = JSONArray(sharedPref.getString("data_booking", "[]"))
        val list = ArrayList<org.json.JSONObject>()

        for (i in 0 until jsonArray.length()) {
            list.add(jsonArray.getJSONObject(i))
        }

        // ✅ Tampilkan pesan jika belum ada booking
        if (list.isEmpty()) {
            tvKosong.visibility  = View.VISIBLE
            recycler.visibility  = View.GONE
        } else {
            tvKosong.visibility  = View.GONE
            recycler.visibility  = View.VISIBLE
            recycler.adapter     = StatusAdapter(list)
        }
    }
}