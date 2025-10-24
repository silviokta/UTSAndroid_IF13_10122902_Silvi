package edu.silviokta.utsandroid_if13_10122990_silvi.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import edu.silviokta.utsandroid_if13_10122990_silvi.databinding.FragmentOutputBinding
import edu.silviokta.utsandroid_if13_10122990_silvi.viewmodel.RegistrationViewModel

@AndroidEntryPoint
class OutputFragment : Fragment() {

    private var _b: FragmentOutputBinding? = null
    private val b get() = _b!!
    private val vm by activityViewModels<RegistrationViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentOutputBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm.form.observe(viewLifecycleOwner) { f ->
            b.tvJenisTesValue.text = f.jenisTes
            b.tvTglKonfirmasiValue.text = f.tglTerkonfirmasi
            b.tvNikValue.text = f.nik
            b.tvNamaValue.text = f.nama
            b.tvTglLahirValue.text = f.tglLahir
            b.tvKelaminValue.text = f.jenisKelamin
            b.tvHubunganValue.text = f.hubungan
        }

        b.btnUbah.setOnClickListener { findNavController().navigateUp() }
        b.btnDapatkanAkses.setOnClickListener {
            AccessBottomSheet().show(parentFragmentManager, "access")
        }
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}