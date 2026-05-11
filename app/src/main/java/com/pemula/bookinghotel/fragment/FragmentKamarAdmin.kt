package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.Viewmodel.KamarviewModel
import com.pemula.bookinghotel.adapter.KamarAdapterAdmin
import com.pemula.bookinghotel.databinding.FragmentKamarBinding

class FragmentKamarAdmin : Fragment() {

    private lateinit var binding: FragmentKamarBinding
    private val viewModel: KamarviewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentKamarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        viewModel.kamarList.observe(viewLifecycleOwner) { list ->

            val adapter = KamarAdapterAdmin(list) { kamar ->

                val fragment = FragmentEditRoom().apply {
                    arguments = Bundle().apply {
                        putInt("id", kamar.id)
                        putInt("typeId", kamar.typeId)
                    }
                }

                parentFragmentManager.beginTransaction()
                    .replace(R.id.frameContainer, fragment)
                    .addToBackStack(null)
                    .commit()
            }

            binding.rvKamar.layoutManager = LinearLayoutManager(requireContext())
            binding.rvKamar.adapter = adapter
        }

        viewModel.fetchKamar()
    }
}