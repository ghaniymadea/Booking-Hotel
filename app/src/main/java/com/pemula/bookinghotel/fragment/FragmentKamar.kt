package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pemula.bookinghotel.Viewmodel.KamarviewModel
import com.pemula.bookinghotel.adapter.KamarAdapter
import com.pemula.bookinghotel.databinding.FragmentKamarBinding
import com.pemula.bookinghotel.model.Kamar

class FragmentKamar : Fragment() {

    private var _binding: FragmentKamarBinding? = null
    private val binding get() = _binding!!

    private lateinit var kamarAdapter: KamarAdapter
    private val kamarViewModel: KamarviewModel by viewModels()

    private val semuaData = mutableListOf<Kamar>()
    private var roleId: Int = ROLE_USER

    companion object {
        private const val ARG_ROLE_ID = "role_id"
        const val ROLE_ADMIN = 1
        const val ROLE_USER = 2

        fun newInstance(roleId: Int): FragmentKamar {
            val fragment = FragmentKamar()
            val args = Bundle()
            args.putInt(ARG_ROLE_ID, roleId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        roleId = arguments?.getInt(ARG_ROLE_ID, ROLE_USER) ?: ROLE_USER
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKamarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvJudul.text = if (roleId == ROLE_ADMIN) "Kamar (Admin)" else "Kamar Tersedia"

        setupRecyclerView()
        observeData()
        kamarViewModel.fetchKamar() // 🔥 Ambil dari API
        setupFilter()
    }

    private fun setupRecyclerView() {
        kamarAdapter = KamarAdapter(roleId) { kamar ->
            if (roleId == ROLE_ADMIN) {
                Toast.makeText(requireContext(), "Kamar: ${kamar.name}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Booking ${kamar.name}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.rvKamar.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = kamarAdapter
        }
    }

    private fun observeData() {
        // 🔥 Data dari API
        kamarViewModel.kamarList.observe(viewLifecycleOwner) { kamars ->
            semuaData.clear()
            semuaData.addAll(kamars)
            kamarAdapter.submitList(semuaData.toList())
        }

        // Error
        kamarViewModel.error.observe(viewLifecycleOwner) { pesan ->
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupFilter() {
        binding.chipSemua.setOnClickListener {
            kamarAdapter.submitList(semuaData.toList())
        }

        // Filter by harga (sesuaikan kebutuhan)
        binding.chipTersedia.setOnClickListener {
            kamarAdapter.submitList(semuaData.filter { it.pricePerNight <= 300000 })
        }

        binding.chipTidakTersedia.setOnClickListener {
            kamarAdapter.submitList(semuaData.filter { it.pricePerNight > 300000 })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}