package edu.silviokta.utsandroid_if13_10122990_silvi.view

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.silviokta.utsandroid_if13_10122990_silvi.R
import edu.silviokta.utsandroid_if13_10122990_silvi.databinding.FragmentInputBinding
import edu.silviokta.utsandroid_if13_10122990_silvi.viewmodel.RegistrationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@AndroidEntryPoint
class InputFragment : Fragment() {

    private var _b: FragmentInputBinding? = null
    private val b get() = _b!!
    private val vm by activityViewModels<RegistrationViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _b = FragmentInputBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // --- INPUT TANGGAL: bisa ketik + bisa pilih dari picker ---
        attachDateMask(b.etTglKonfirmasi)
        attachDateMask(b.etTglLahir)

        // End icon kalender -> buka MaterialDatePicker (mode input TEXT)
        b.tilTglKonfirmasi.setEndIconOnClickListener {
            showDatePicker { picked -> b.etTglKonfirmasi.setText(picked) }
        }
        b.tilTglLahir.setEndIconOnClickListener {
            showDatePicker { picked -> b.etTglLahir.setText(picked) }
        }

        // (Opsional) klik pada editText juga boleh buka picker
        b.etTglKonfirmasi.setOnClickListener { showDatePicker { b.etTglKonfirmasi.setText(it) } }
        b.etTglLahir.setOnClickListener { showDatePicker { b.etTglLahir.setText(it) } }

        // --- SIMPAN ---
        b.btnSimpan.setOnClickListener {
            // Validasi cepat format tanggal (dd/MM/yyyy)
            val tglKonf = b.etTglKonfirmasi.text?.toString().orEmpty()
            val tglLahir = b.etTglLahir.text?.toString().orEmpty()
            var hasError = false
            if (!isValidDateDDMMYYYY(tglKonf)) {
                b.etTglKonfirmasi.error = getString(R.string.err_fmt_tanggal) // buat string ini di strings.xml
                hasError = true
            }
            if (!isValidDateDDMMYYYY(tglLahir)) {
                b.etTglLahir.error = getString(R.string.err_fmt_tanggal)
                hasError = true
            }
            if (hasError) return@setOnClickListener

            vm.updateForm { f ->
                f.copy(
                    jenisTes = selectedText(b.rgJenisTes),
                    tglTerkonfirmasi = tglKonf,
                    nik = b.etNik.text.toString().trim(),
                    nama = b.etNama.text.toString().trim(),
                    tglLahir = tglLahir,
                    jenisKelamin = selectedText(b.rgKelamin),
                    hubungan = selectedText(b.rgHubungan),
                    agree = b.cbAgree.isChecked
                )
            }

            if (vm.isValid()) {
                findNavController().navigate(R.id.outputFragment)
            } else {
                Snackbar.make(b.root, getString(R.string.msg_form_invalid), Snackbar.LENGTH_LONG).show()
            }
        }

        // --- Bottom sheet “Dapatkan Akses” ---
        b.btnAkses.setOnClickListener {
            AccessBottomSheet().show(parentFragmentManager, "access")
        }

        // --- Restore preview kalau balik dari output ---
        vm.form.observe(viewLifecycleOwner) { f ->
            if (f.nik.isNotBlank()) {
                when (f.jenisTes) {
                    getString(R.string.rapid_antigen) -> b.rbRapid.isChecked = true
                    getString(R.string.pcr) -> b.rbPcr.isChecked = true
                }
                b.etTglKonfirmasi.setText(f.tglTerkonfirmasi)
                b.etNik.setText(f.nik)
                b.etNama.setText(f.nama)
                b.etTglLahir.setText(f.tglLahir)
                when (f.jenisKelamin) {
                    getString(R.string.laki) -> b.rbLaki.isChecked = true
                    getString(R.string.perempuan) -> b.rbPerempuan.isChecked = true
                }
                when (f.hubungan) {
                    getString(R.string.orgt) -> b.rbOrangtua.isChecked = true
                    getString(R.string.suami_istri) -> b.rbSuamiIstri.isChecked = true
                    getString(R.string.anak) -> b.rbAnak.isChecked = true
                    getString(R.string.kerabat) -> b.rbKerabat.isChecked = true
                }
                b.cbAgree.isChecked = f.agree
            }
        }
    }

    // ---------- Helpers ----------
    private fun selectedText(rg: android.widget.RadioGroup): String {
        val id = rg.checkedRadioButtonId
        if (id == -1) return ""
        return rg.findViewById<RadioButton>(id).text.toString()
    }

    /** MaterialDatePicker dengan INPUT_MODE_TEXT agar bisa ketik manual */
    private fun showDatePicker(onPicked: (String) -> Unit) {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.pilih_tanggal)) // buat string “Pilih tanggal”
            .setInputMode(MaterialDatePicker.INPUT_MODE_TEXT)
            .build()

        picker.addOnPositiveButtonClickListener { utcMillis ->
            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
            onPicked(fmt.format(java.util.Date(utcMillis)))
        }
        picker.show(parentFragmentManager, "date")
    }

    /** Masker input dd/MM/yyyy saat user mengetik */
    private fun attachDateMask(edit: com.google.android.material.textfield.TextInputEditText) {
        edit.addTextChangedListener(object : TextWatcher {
            var isEditing = false
            override fun afterTextChanged(s: Editable?) {
                if (isEditing) return
                isEditing = true
                val digits = s.toString().replace("[^\\d]".toRegex(), "")
                val b = StringBuilder()
                for (i in digits.indices) {
                    b.append(digits[i])
                    if (i == 1 || i == 3) b.append('/')
                    if (i >= 7) break
                }
                edit.setText(b.toString())
                edit.setSelection(edit.text?.length ?: 0)
                isEditing = false
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun isValidDateDDMMYYYY(text: String): Boolean {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
        sdf.isLenient = false
        return try { sdf.parse(text); true } catch (_: Exception) { false }
    }

    // (opsional) kalau mau tetap simpan versi DatePickerDialog lama
    private fun showDate(target: com.google.android.material.textfield.TextInputEditText) {
        val c = Calendar.getInstance()
        val dialog = DatePickerDialog(
            requireContext(),
            { _, y, m, d -> target.setText(String.format(Locale("id","ID"), "%02d/%02d/%04d", d, m + 1, y)) },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}

/** BottomSheet “Akses Berhasil” */
class AccessBottomSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.bottom_sheet_access, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<View>(R.id.btnOk).setOnClickListener {
            dismiss()
            requireActivity().finish() // sesuai requirement
        }
    }
}
