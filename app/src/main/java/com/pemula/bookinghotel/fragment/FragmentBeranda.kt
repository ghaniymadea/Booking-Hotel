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
import com.pemula.bookinghotel.adapter.KamarAdapter
import com.pemula.bookinghotel.model.Kamar
import java.util.*

class FragmentBeranda : Fragment() {

    private val kamarViewModel: KamarviewModel by viewModels()
    private lateinit var kamarAdapter: KamarAdapter

    private var semuaData = mutableListOf<Kamar>()
    private var filterKeyword = ""
    private lateinit var layoutEmpty: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_beranda, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        layoutEmpty = view.findViewById(R.id.layoutEmpty)

        val recycler = view.findViewById<RecyclerView>(R.id.rvKamar)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        kamarAdapter = KamarAdapter(2) { kamar ->
            // Navigasi ke FragmentFormBooking dengan data kamar
            val fragment = FragmentFormBooking().apply {
                arguments = Bundle().apply {
                    putInt("roomId", kamar.id)
                    putString("roomName", kamar.name)
                    putDouble("price", kamar.pricePerNight.toDouble())
                }
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.frameLayout, fragment)
                .addToBackStack(null)
                .commit()
        }

        recycler.adapter = kamarAdapter

        setupSearch(view)
        setupDatePicker(view)
        observeData()

        kamarViewModel.fetchKamar()
    }

    private fun observeData() {
        kamarViewModel.kamarList.observe(viewLifecycleOwner) { kamars ->
            semuaData.clear()
            semuaData.addAll(kamars)
            applyFilter()
        }
        kamarViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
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

    private fun setupDatePicker(view: View) {
        val tvCheckIn = view.findViewById<TextView>(R.id.tvCheckIn)
        val cardDate  = view.findViewById<View>(R.id.cardDateStrip)
        cardDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, y, m, d -> tvCheckIn.text = "$d/${m + 1}/$y" },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun applyFilter() {
        val filtered = semuaData.filter { kamar ->
            filterKeyword.isEmpty() || kamar.name.lowercase().contains(filterKeyword)
        }
        layoutEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        kamarAdapter.submitList(filtered)
    }
}