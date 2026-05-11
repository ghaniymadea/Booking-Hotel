package com.pemula.bookinghotel.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.Viewmodel.KamarviewModel
import com.pemula.bookinghotel.adapter.KamarAdapterUser
import com.pemula.bookinghotel.model.Kamar
import java.util.*

class FragmentBeranda : Fragment() {

    private val kamarViewModel: KamarviewModel by viewModels()

    private lateinit var kamarAdapter: KamarAdapterUser
    private lateinit var layoutEmpty: LinearLayout

    private lateinit var tvCheckIn: TextView
    private lateinit var tvCheckOut: TextView

    private var semuaData = mutableListOf<Kamar>()
    private var filterKeyword = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_beranda, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.rvKamar)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        // ✅ USER ADAPTER
        kamarAdapter = KamarAdapterUser { kamar ->

            val fragment = FragmentFormBooking().apply {
                arguments = Bundle().apply {
                    putInt("roomId", kamar.id)
                    putString("roomName", kamar.name ?: "")
                    putDouble("price", kamar.pricePerNight.toDouble())
                }
            }

            // 🔥 FIX: pakai frameLayout
            activity?.supportFragmentManager?.beginTransaction()
                ?.replace(R.id.frameLayout, fragment)
                ?.addToBackStack(null)
                ?.commit()
        }

        recycler.adapter = kamarAdapter

        setupViews(view)
        setupSearch(view)
        setupDatePicker()

        observeData()
        kamarViewModel.fetchKamar()
    }

    private fun setupViews(view: View) {
        tvCheckIn = view.findViewById(R.id.tvCheckIn)
        tvCheckOut = view.findViewById(R.id.tvCheckOut)
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()

        tvCheckIn.setOnClickListener {
            DatePickerDialog(requireContext(),
                { _, y, m, d -> tvCheckIn.text = "$d/${m + 1}/$y" },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        tvCheckOut.setOnClickListener {
            DatePickerDialog(requireContext(),
                { _, y, m, d -> tvCheckOut.text = "$d/${m + 1}/$y" },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupSearch(view: View) {
        val etSearch = view.findViewById<EditText>(R.id.etSearch)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterKeyword = s.toString().lowercase()
                applyFilter()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeData() {
        kamarViewModel.kamarList.observe(viewLifecycleOwner) {
            semuaData.clear()
            semuaData.addAll(it)
            applyFilter()
        }

        kamarViewModel.error.observe(viewLifecycleOwner) {
            if (!it.isNullOrEmpty()) {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun applyFilter() {
        val filtered = semuaData.filter {
            filterKeyword.isEmpty() ||
                    (it.name?.lowercase()?.contains(filterKeyword) == true)
        }

        layoutEmpty.visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE

        kamarAdapter.submitList(filtered)
    }
}