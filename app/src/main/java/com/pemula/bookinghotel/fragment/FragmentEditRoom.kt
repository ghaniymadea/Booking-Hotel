package com.pemula.bookinghotel.fragment

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.pemula.bookinghotel.R
import com.pemula.bookinghotel.Viewmodel.KamarviewModel
import com.pemula.bookinghotel.model.UpdateKamarRequest

class FragmentEditRoom : Fragment() {

    private var id = 0
    private var typeId = 0

    private val viewModel: KamarviewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            id = it.getInt("id")
            typeId = it.getInt("typeId")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_edit_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val etName = view.findViewById<EditText>(R.id.etName)
        val etPrice = view.findViewById<EditText>(R.id.etRoomPrice)
        val btn = view.findViewById<Button>(R.id.btnUpdate)

        btn.setOnClickListener {

            val name = etName.text.toString()
            val price = etPrice.text.toString().toIntOrNull()

            if (name.isEmpty() || price == null) {
                Toast.makeText(requireContext(), "Isi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = UpdateKamarRequest(id, typeId, name, price)
            viewModel.updateKamar(request)
        }

        viewModel.success.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }
}